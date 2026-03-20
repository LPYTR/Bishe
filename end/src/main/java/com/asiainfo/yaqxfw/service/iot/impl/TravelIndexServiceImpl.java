package com.asiainfo.yaqxfw.service.iot.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.asiainfo.yaqxfw.Exception.iot.MyRuntimeException;
import com.asiainfo.yaqxfw.config.JDBCUtil;
import com.asiainfo.yaqxfw.entity.iot.*;
import com.asiainfo.yaqxfw.mapper.RainLiveMapper;
import com.asiainfo.yaqxfw.mapper.TemperatureLiveMapper;
import com.asiainfo.yaqxfw.mapper.iot.TravelIndexMapper;
import com.asiainfo.yaqxfw.service.FileUploadService;
import com.asiainfo.yaqxfw.service.iot.TravelIndexService;
import com.asiainfo.yaqxfw.util.AjaxResult;
import com.asiainfo.yaqxfw.util.MD5Util;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.microsoft.sqlserver.jdbc.SQLServerException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;


import java.util.*;

/**
 * @author 86173
 * @description 针对表【travel-index】的数据库操作Service实现
 * @createDate 2024-08-19 13:08:37
 */
@Service
@Slf4j
public class TravelIndexServiceImpl extends ServiceImpl<TravelIndexMapper, TravelIndex> implements TravelIndexService {
    @Value("${minio.internetUrl}")
    private String MINOLOCATION;

    private static final String APPID = "fpcmok8vpla13clrs8e2";
    private static final String APPSECRET = "zjMRxSW39BlRiEjqg9Nl";
    private static final String getchannelListUrl = "https://mojing.sctel.com.cn/api/v3/channel/listByOrgId?id=1227125175908769793";
    private static final String getplayUrl = "https://mojing.sctel.com.cn/api/v3/channel/RealTimeVideo/%s?natType=%s&transType=%s&nAudioType=%s";
    private static final String SUFFIX = "/yaqx/travel_pic/";
    @Autowired
    private TravelIndexMapper travelIndexMapper;

    @Autowired
    private RainLiveMapper rainLiveMapper;
    @Autowired
    private TemperatureLiveMapper temperatureLiveMapper;
    @Autowired
    private FileUploadService fileUploadService;
    @Autowired
    private RestTemplate restTemplate;

    /**
     * 获取所有景区
     *
     * @return
     */
    @Override
    public AjaxResult getAllScenicSpot() {
        AjaxResult ajaxResult = new AjaxResult();
        List<ScenicSpotInfo> list = travelIndexMapper.getAllScenicSpot();
        if (CollectionUtil.isEmpty(list)) {
            return AjaxResult.error("暂无数据！");
        }
        for (ScenicSpotInfo r : list) {
            if (StrUtil.isBlank(r.getWsId())) {
                continue;
            }
            List<RainLiveWithCoordinate> rainLiveGisData = rainLiveMapper.getRainLiveGisDataTravel(r.getWsId());
            if (CollectionUtil.isEmpty(rainLiveGisData)) {
                continue;
            }
            r.setRainLiveWithCoordinate(rainLiveGisData.get(0));
            List<TemperatureLiveWithCoordinate> temperatureLiveGisDataTravel = temperatureLiveMapper.getTemperatureLiveGisDataTravel(r.getWsId());
            if (CollectionUtil.isEmpty(temperatureLiveGisDataTravel)) {
                continue;
            }
            r.setTemperatureLiveWithCoordinate(temperatureLiveGisDataTravel.get(0));
        }
        return ajaxResult.put("data", getScenicSpotInfo(list));
    }


    /**
     * 根据dsid获取景区指数
     *
     * @param dsid
     * @return
     */
    @Override
    public AjaxResult getScenicSpotIndex(String dsid) {
        if (StrUtil.isBlank(dsid)) {
            return AjaxResult.error("参数错误");
        }
        List<TravelIndex> travelIndexList = travelIndexMapper.getTravelIndexByDsid(dsid);
        return new AjaxResult().put("data", travelIndexList);
    }

    /**
     * 关键词搜索
     *
     * @param spotSearchDto
     * @return
     */
    @Override
    public AjaxResult search(SpotSearchDto spotSearchDto) {
        if (spotSearchDto == null) {
            return AjaxResult.error("请输入查询条件");
        }
        List<ScenicSpotInfo> list = travelIndexMapper.search(spotSearchDto.getScenicClass(), spotSearchDto.getScenicName(), spotSearchDto.getKeyword(), spotSearchDto.getCounty());

        return new AjaxResult().put("data", getScenicSpotInfo(list));
    }

    /**
     * 获取景区实时数据
     *
     * @param county
     * @param town
     * @param scenicName
     * @param scenicClass
     * @param wsId
     * @return
     */
    @Override
    public AjaxResult getActualTravelData(String county, String town, String scenicName, String scenicClass, String wsId) {
        List<ActualTravelData> list = travelIndexMapper.getActualTravelData(county, town, scenicName, scenicClass, wsId);
        //相关景区的wsid获取实时数据
        Integer elementNum = 0;
        for (ActualTravelData d : list) {
            List<Hs7384> excute = new ArrayList<>();
            List<Hs7384> excute1 = new ArrayList<>();
            try {
//                String sql = "select * from H"+d.getWsId()+" order by TT desc";
            String sql = String.format("select * from CAWSAnyWhereServer.dbo.H%s order by TT desc", d.getWsId());
            excute = JDBCUtil.execute(sql, Hs7384.class, new ArrayList<>());
            System.out.println(excute1);
            } catch (Exception e) {
                e.printStackTrace();
                throw new RuntimeException("景区实况连接H" + d.getWsId() + "表失败");
            }
//            if (CollectionUtil.isEmpty(excute)) {
//                log.error("数据为空或数据库连接失败："+"H"+d.getWsId());
//                throw new MyRuntimeException("数据为空或数据库连接失败",500);
//            }
            elementNum = d.getElementNum();
            if (elementNum == null) {
                throw new MyRuntimeException("要素个数为空", 500);
            }
            if (elementNum == 1) {
                d.setRainfall(excute.get(0).getBA() * 0.1);
                d.setTime(excute.get(0).getTT());
            } else if (elementNum == 2) {
                d.setTemperature(excute.get(0).getBC() * 0.1);
                d.setRainfall(excute.get(0).getBA() * 0.1);
                d.setTime(excute.get(0).getTT());
            } else if (elementNum >= 4) {
                d.setTemperature(excute.get(0).getBC() * 0.1);
                d.setRainfall(excute.get(0).getBA() * 0.1);
                d.setWindSpeed(excute.get(0).getAF() * 0.1);
                d.setWindDirection(excute.get(0).getAE());
                d.setTime(excute.get(0).getTT());
            }
        }
        return new AjaxResult().put("data", list);
    }

    /**
     * 景区简介
     *
     * @param dsid
     * @param scenicName
     * @return
     */
    @Override
    public AjaxResult IntroductionOfScenicSpot(String dsid, String scenicName) {
        List<TravelInformation> data = travelIndexMapper.IntroductionOfScenicSpot(dsid, scenicName);
        for (TravelInformation d : data) {
            if (StrUtil.isBlank(d.getJsid())) {
                throw new MyRuntimeException("景区编号为空", 500);
            }
            String url = MINOLOCATION + SUFFIX + d.getJsid() + d.getLabel() + ".jpg";
            d.setUrl(url);
        }
        return new AjaxResult().put("data", data);
    }

    /**
     * 视频监控
     *
     * @return
     */
    @Override
    public AjaxResult videoMonitoring(double lat1, double lon1, String natType, String transType, String nAudioType, Boolean isList) {
        if (isList == null) {
            return AjaxResult.error("参数错误，请选择是否仅需要监控列表！");
        }
        //组织id 1227125175908769793
        ResponseEntity<Map> response = sendRequest(getchannelListUrl);
//        //通道列表
        List<ChannelInfo> channelList = (List) response.getBody().get("data");
        if (CollectionUtil.isEmpty(channelList)) {
            return AjaxResult.error("暂无监控视频");
        }
        channelList = linkedMapTypeListToObjectList(channelList, ChannelInfo.class);
        if (isList) {
            return new AjaxResult().put("data", channelList);
        }
        String nearestCityId = findNearestCityId(lat1, lon1, channelList);
        if (StrUtil.isBlank(nearestCityId)) {
            return AjaxResult.error("暂无监控视频");
        }
        String url = String.format(getplayUrl, nearestCityId, natType, transType, nAudioType);
        ResponseEntity<Map> entity = sendRequest(url);
        Object data = entity.getBody().get("data");
        return new AjaxResult().put("data", data);
    }

    public <T> List<T> linkedMapTypeListToObjectList(List<T> lst, Class<T> responseType) {
        // 处理linkedHashMap
        lst = JSONObject.parseArray(JSONObject.toJSONString(lst)).toJavaList(responseType);
        return lst;
    }

    public ResponseEntity<Map> sendRequest(String url) {
        String encode = getHeader();
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.add("Authorization", encode);
        HttpEntity fromEntity = new HttpEntity(httpHeaders);
        return restTemplate.exchange(
                url,
                HttpMethod.GET,
                fromEntity,
                Map.class
        );
    }

    /**
     * 计算两个经纬度之间的距离（单位：米）
     * 使用Haversine公式
     *
     * @param lat1 第一个点的纬度
     * @param lon1 第一个点的经度
     * @param lat2 第二个点的纬度
     * @param lon2 第二个点的经度
     * @return 两点之间的距离（米）
     */
    private double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371; // 地球平均半径，单位为公里

        double phi1 = Math.toRadians(lat1);
        double phi2 = Math.toRadians(lat2);
        double deltaPhi = Math.toRadians(lat2 - lat1);
        double deltaLambda = Math.toRadians(lon2 - lon1);

        double a = Math.sin(deltaPhi / 2.0) * Math.sin(deltaPhi / 2.0) +
                Math.cos(phi1) * Math.cos(phi2) *
                        Math.sin(deltaLambda / 2.0) * Math.sin(deltaLambda / 2.0);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return R * c * 1000;
    }

    /**
     * 根据给定的经纬度，找出最近的ChannelInfo对象并返回其citId
     *
     * @param targetLat    给定的纬度
     * @param targetLon    给定的经度
     * @param channelInfos ChannelInfo对象列表
     * @return 最近的ChannelInfo对象的citId 或 null 如果列表为空
     */
    public String findNearestCityId(double targetLat, double targetLon, List<ChannelInfo> channelInfos) {
        if (channelInfos == null || channelInfos.isEmpty()) {
            return null;
        }

        ChannelInfo nearest = null;
        double minDistance = Double.MAX_VALUE;

        for (ChannelInfo info : channelInfos) {
            double distance = calculateDistance(targetLat, targetLon, info.getLatitude().doubleValue(), info.getLongitude().doubleValue());
            if (distance < minDistance) {
                minDistance = distance;
                nearest = info;
            }
        }

        return nearest != null ? nearest.getCitId() : null;
    }


    private String getHeader() {
        long timeStamp = System.currentTimeMillis();
        String sign = MD5Util.getMD5(APPID + APPSECRET + timeStamp);
        VideoHeader videoHeader = new VideoHeader();
        videoHeader.setAppId(APPID);
        videoHeader.setTime(timeStamp + "");
        videoHeader.setSign(sign);
        Base64.Encoder encoder = Base64.getEncoder();
        String jsonString = JSONObject.toJSONString(videoHeader);
        String encode = encoder.encodeToString(jsonString.getBytes());
        return encode;
    }


    private Set<ScenicSpotInfo> getScenicSpotInfo(List<ScenicSpotInfo> list) {
        if (CollectionUtil.isEmpty(list)) {
            throw new MyRuntimeException("暂无数据！", 500);
        }
        list.forEach(d -> {
            List<TravelIndex> travelIndexList = travelIndexMapper.getTravelIndexByDsid(d.getDsid());

            d.setTravelIndexList(travelIndexList);
        });
        return new HashSet<>(list);
    }
}
