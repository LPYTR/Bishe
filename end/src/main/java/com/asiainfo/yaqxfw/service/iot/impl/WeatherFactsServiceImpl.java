package com.asiainfo.yaqxfw.service.iot.impl;



import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.asiainfo.yaqxfw.Exception.iot.MyRuntimeException;
import com.asiainfo.yaqxfw.config.JDBCUtil;
import com.asiainfo.yaqxfw.entity.*;
import com.asiainfo.yaqxfw.entity.iot.*;
import com.asiainfo.yaqxfw.mapper.*;
import com.asiainfo.yaqxfw.mapper.iot.Temperature24hValMapper;
import com.asiainfo.yaqxfw.mapper.iot.TravelIndexMapper;
import com.asiainfo.yaqxfw.service.iot.WeatherFactsService;
import com.asiainfo.yaqxfw.util.AjaxResult;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * @author Shi
 * @version 1.0
 * @description: 天气实况服务类
 * @date 2024/8/4 14:35
 */
@Service
@Slf4j
public class WeatherFactsServiceImpl implements WeatherFactsService {


    private static final List<String> TIMELIST = Arrays.asList("1h", "3h", "6h", "12h", "24h", "minute");
    private static final List<String> TEMLIST = Arrays.asList("minute", "max", "min", "subtract");
    BigDecimal threshold0 = new BigDecimal(0);
    BigDecimal threshold4_9 = new BigDecimal(4.9);
    BigDecimal threshold9_9 = new BigDecimal(9.9);
    BigDecimal threshold19_9 = new BigDecimal(19.9);
    BigDecimal threshold20 = new BigDecimal(20);
    BigDecimal threshold24_9 = new BigDecimal(24.9);
    BigDecimal threshold49_9 = new BigDecimal(49.9);
    BigDecimal threshold99_9 = new BigDecimal(99.9);
    BigDecimal threshold100 = new BigDecimal(100);

    private DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Autowired
    private ApplicationContext applicationContext;
    @Autowired
    private Rain1hYbMapper rain1hYbMapper;
    @Autowired
    private DisasterPointInfoMapper disasterPointInfoMapper;
    @Autowired
    private StationMapper stationMapper;
    @Autowired
    private TemperatureLiveMapper temperatureLiveMapper;
    @Autowired
    private WeatherForecastMapper weatherForecastMapper;//未来24小时
    @Autowired
    private RainLiveMapper rainLiveMapper;
    @Autowired
    private TravelIndexMapper travelIndexMapper;
    @Autowired
    private Temperature24hValMapper temperature24hValMapper;

    /**
     * 实况数据
     *
     * @param county
     * @param pageQuery
     * @return
     */
    @Override
    public AjaxResult getActualStatistics(String county, String wsId, Boolean isTravel, PageQuery pageQuery) {
        AjaxResult result = new AjaxResult();
        if (isTravel == null) {
            return AjaxResult.error("请选择是否为景区！");
        }
        Integer pageSize = pageQuery.getPageSize();
        Integer pageNum = pageQuery.getPageNum();
//        List<String> wsIdList = null;
        List<String> rainWsIdList = null;
        List<String> windWsIdList = null;
        List<String> temperatureWsIdList = null;
        List<String> humidityWsIdList = null;
        if (isTravel) {
            //获取景区观测点id
            List<ActualTravelData> list = travelIndexMapper.getActualTravelData(county, null, null, null, wsId);
//            wsIdList = list.stream().map(ActualTravelData::getWsId).collect(Collectors.toList());
            rainWsIdList = extractWsIds(list, ActualTravelData::getElementNum, 1);
            temperatureWsIdList = extractWsIds(list, ActualTravelData::getElementNum, 2);
            windWsIdList = extractWsIds(list, ActualTravelData::getElementNum, 4);
            humidityWsIdList = extractWsIds(list, ActualTravelData::getElementNum, 5);
            county = null;
            result.put("ScenicData", list);
        }
        if (pageNum == null || pageSize == null) {
            return AjaxResult.error("分页参数错误");
        }
        PageResult WindData =
                getPagedData(WindLive.class, county, wsId, WindLive::getSzx, WindLive::getWsId,
                        pageQuery, "update_time>GETDATE()-0.25", windWsIdList,isTravel);
        PageResult rainData =
                getPagedData(RainLive.class, county, wsId, RainLive::getCounty, RainLive::getWsId,
                        pageQuery, "update_time BETWEEN DATEADD(HOUR, -1, GETDATE()) AND GETDATE()", rainWsIdList,isTravel);
        PageResult temperatureData =
                getPagedData(TemperatureLive.class, county, wsId, TemperatureLive::getSzx, TemperatureLive::getWsId,
                        pageQuery, "update_time>GETDATE()-0.25 AND (dqqw != -1.0 OR zdqw != -1.0)", temperatureWsIdList,isTravel);
        PageResult humidityData =
                getPagedData(HumidityLive.class, county, wsId, HumidityLive::getSzx, HumidityLive::getWsId,
                        pageQuery, "update_time>GETDATE()-0.25", humidityWsIdList,isTravel);
        result.put("WindData", WindData.getTotal() == 0 ? null : WindData);
        result.put("rainData", rainData.getTotal() == 0 ? null : rainData);
        result.put("temperatureData", temperatureData.getTotal() == 0 ? null : temperatureData);
        result.put("humidityData", humidityData.getTotal() == 0 ? null : humidityData);
        return result;
    }
    private List<String> extractWsIds(List<ActualTravelData> list, Function<ActualTravelData, Integer> elementNumGetter, int threshold) {
        return list.stream()
                .filter(data -> elementNumGetter.apply(data) >= threshold)
                .map(ActualTravelData::getWsId)
                .collect(Collectors.toList());
    }

    /**
     * 雨量实况和预报
     *
     * @param user
     * @param pageQuery
     * @return
     */
    @Override
    public AjaxResult getActualRainfallAndForecast(String user, PageQuery pageQuery) {
        if (StringUtils.isBlank(user)) {
            return AjaxResult.error("用户不能为空");
        }
        PageHelper.startPage(pageQuery.getPageNum(), pageQuery.getPageSize());
        AjaxResult result = new AjaxResult();
        LocalDateTime now = LocalDateTime.now();
        String startTime = dateTimeFormatter.format(LocalDateTime.of(now.toLocalDate(), LocalTime.MIN));
        String endTime = dateTimeFormatter.format(LocalDateTime.of(now.toLocalDate(), LocalTime.MAX));
        List<RainLiveAndForecast> list = rain1hYbMapper.getRainfallAndForecast(user, startTime, endTime);
        PageResult pageResult = getPageResult(list);
        result.put("data", pageResult);
        return result;
    }

    /**
     * 雨量检测和预警
     *
     * @param rainfallDetectionDto
     * @return
     */
    @Override
    public AjaxResult rainfallDetectionAndAlarm(RainfallDetectionDto rainfallDetectionDto) {
        AjaxResult result = new AjaxResult();
        //此处可以用注解
        String user = rainfallDetectionDto.getUser();
        if (StrUtil.isBlank(user)) {
            return AjaxResult.error("参数错误");
        }
        List<RainLiveAndForecast> rainfallAndForecast = rain1hYbMapper.getRainfallAndForecast
                (user, rainfallDetectionDto.getBegin(), rainfallDetectionDto.getEnd());
        if (CollectionUtil.isEmpty(rainfallAndForecast)) {
            return AjaxResult.error("暂无数据");
        }
        //雨量统计
        List<RainLiveGis> rainfallStatistics = getRainfallStatistics(rainfallAndForecast, rainfallDetectionDto.getTime());//总降雨量
        result.put("RainfallSum", rainfallStatistics);
//        分段统计
        Map<String, Object> fractionalRainfallStatistics = FractionalRainfallStatistics(rainfallStatistics);
        result.put("fractionalRainfallData", fractionalRainfallStatistics);
        return result;
    }

    /**
     * 施工现场雨量预报
     *
     * @param dscalss
     * @param county
     * @param town
     * @return
     */
    @Override
    public AjaxResult getConstructionSiteRainfallForecast(String dscalss, String county, String town) {
        AjaxResult result = new AjaxResult();
        List<ConstructionRainfall> list = disasterPointInfoMapper.getConstructionSiteRainfall(dscalss, county, town);
        if (CollectionUtil.isEmpty(list)) {
            return AjaxResult.error("暂无数据");
        }
        //获得站点编号
        List<String> qxsidList = list.stream().map(ConstructionRainfall::getQxsid).collect(Collectors.toList());
        //实时雨量和1小时预测
        List<RainLiveAndForecast> liveAndForecastList = rain1hYbMapper.getLiveAndForecastByQxsid(qxsidList);
        list.forEach(l -> liveAndForecastList.forEach(r -> {
            if (l.getQxsid().equals(r.getWsId())) {
                l.setRainLiveAndForecast(r);
            }
        }));
        result.put("data", list);
        return result;
    }

    /**
     * 气温检测预警
     *
     * @param temperatureDetectionDto
     * @return
     */
    @Override
    public AjaxResult temperatureDetection(TemperatureDetectionDto temperatureDetectionDto) {
        AjaxResult result = new AjaxResult();
        String user = temperatureDetectionDto.getUser();
        if (StrUtil.isBlank(user)) {
            return AjaxResult.error("参数错误，用户不能为空！");
        }
        String time = temperatureDetectionDto.getTime();
        String begin = temperatureDetectionDto.getBegin();
        String end = temperatureDetectionDto.getEnd();
        if(StrUtil.isBlank(begin)||StrUtil.isBlank(end)){
            return AjaxResult.error("参数错误，时间不能为空！");
        }
        checkTimeParam(time);
        //获取站点信息
        List<Station> stationList = stationMapper.getStationInfoByUser(user);
        if (CollectionUtil.isEmpty(stationList)) {
            return AjaxResult.error("暂无数据");
        }
        List<TemperatureLiveGis> list = new ArrayList<>();
        if (time.equals("minute")) {
            list = getMinuteTemperature(stationList,begin,end);
        } else {
            int numbers = getNumbers(time);//获取需要几个小时的数据
            for (Station s : stationList) {
                String sql = "select * from+"+"H"+s.getSid()+ "where SID = ? order by TT desc";
                List<Hs7384> dataList = new ArrayList<>();
                try {
                    dataList = JDBCUtil.execute(sql, Hs7384.class, Arrays.asList(s.getSid()));
                }catch (Exception e){
                    throw new RuntimeException("连接"+s.getSid()+"所在表失败");
                }
                if (CollectionUtil.isEmpty(dataList)) {
                    log.error("数据为空或数据库连接失败："+"H"+s.getSid());
                    throw new MyRuntimeException("数据为空或数据库连接失败",500);
                }
                //根据时间类型累加气温
                TemperatureLiveGis gis = new TemperatureLiveGis(
                        s.getCounty(),
                        s.getTown(),
                        s.getSid(),
                        s.getSname(),
                        Arrays.asList(s.getLon(), s.getLat()),
                        sumBCFieldsWithStreams(dataList, numbers)
                );
                list.add(gis);
            }
        }
        Map<String, Object> fractionaltemperatureStatistics = FractionaltemperatureStatistics(list);
        result.put("data", list);
        result.put("fractionalTemperatureData", fractionaltemperatureStatistics);
        return result;
    }


    /**
     * 累加指定位数的气温
     * @param list
     * @param count
     * @return
     */
    public BigDecimal sumBCFieldsWithStreams(List<Hs7384> list, int count) {
        if (count > list.size()) {
            throw new MyRuntimeException("数据错误，暂无"+count+"小时数据！", 500);
        }
        double sum = list.stream()
                .limit(count)
                .mapToDouble(Hs7384::getBC)
                .sum();

        return BigDecimal.valueOf(sum * 0.1);
    }
        /**
         * 获取分钟气温
         * @param stationList
         * @return
         */
    private List<TemperatureLiveGis> getMinuteTemperature(List<Station> stationList,String begin,String end) {
        List<TemperatureLiveGis> data = new ArrayList<>();
        for (Station s : stationList) {
            List<TemperatureLive> liveList = temperatureLiveMapper.selectList(new LambdaQueryWrapper<TemperatureLive>()
                    .eq(TemperatureLive::getZm, s.getSname())
                     .between(StrUtil.isNotBlank(begin) && StrUtil.isNotBlank(end)
                             ,TemperatureLive::getTime,begin,end)
                    .orderByDesc(TemperatureLive::getUpdateTime));
            if (CollectionUtil.isEmpty(liveList)) {
                continue;
            } else {
                TemperatureLive temperatureLive = liveList.get(0);//只拿第一条
                TemperatureLiveGis gis = new TemperatureLiveGis(
                        s.getCounty(),
                        s.getTown(),
                        temperatureLive.getWsId(),
                        s.getSname(),
                        Arrays.asList(s.getLon(), s.getLat()),
                        temperatureLive.getDqqw()
                );
                data.add(gis);
            }
        }
        return data;
    }

    /**
     * 雨量预警和气温预警的详情
     * @param wsId
     * @return
     */
    @Override
    public AjaxResult getWarningDetails(String wsId) {
        if (StringUtils.isBlank(wsId)){
            return AjaxResult.error("参数错误");
        }
        AjaxResult result = new AjaxResult();
        //获取此用户的相关的站点信息
        List<StationGfzx> stationList = stationMapper.getStationInfoByWsId(wsId);
        result.put("stationInfoList",stationList);
        //获取观测时间，温度，雨量，当前风速。风速方向，入库时间
        if (CollectionUtil.isEmpty(stationList)){
            return AjaxResult.error("暂无数据");
        }
        //获取时间
        List<TemperatureLive> lives = temperatureLiveMapper.selectList(new LambdaQueryWrapper<TemperatureLive>()
                .eq(TemperatureLive::getWsId, wsId)
                .orderByDesc(TemperatureLive::getUpdateTime));
        if (CollectionUtil.isEmpty(lives)){
            return AjaxResult.error("暂无数据");
        }
        Date updateTime = lives.get(0).getUpdateTime();
        List<WarningDetails> details =  stationMapper.getWarningDetails(wsId,updateTime,stationList.get(0).getElementNum());
        result.put("details",details);
        return result;
    }

    /**
     * 雨量实时分布GIS图数据
     * @param county
     * @param town
     * @param timeType
     * @return
     */
    @Override
    public AjaxResult getRainLiveGisData(String county, String town,String timeType) {
        AjaxResult ajaxResult = new AjaxResult();
        checkTimeParam(timeType);
        List<RainLiveWithCoordinate> data =  rainLiveMapper.getRainLiveGisData(county, town);

//        Map<String, HashMap<String, Object>> rainLevels = new HashMap<>();
//        String[] levels = {"小雨", "中雨", "大雨", "暴雨", "大暴雨"};
//        int symbol = 0;
//        for (String s : levels) {
//            HashMap<String, Object> rainLevelMap = new HashMap<>();
//            rainLevelMap.put("rainLevel", s);
//            ArrayList<Object> rainLevelList = new ArrayList<>();
//            rainLevelMap.put("latAndLong", rainLevelList);
//            rainLevelMap.put("symbol", String.valueOf(symbol));
//            rainLevelMap.put("color", "164,245,140,255");
//            rainLevels.put(s, rainLevelMap);
//            symbol += 10;
//        }
//
//        for (RainLiveWithCoordinate item : data) {
//            BigDecimal lat = item.getLat();
//            BigDecimal lon = item.getLon();
//            if (lat == null || lon == null) {
//                continue;
//            }
//            String level = item.getRainLevel();
//
//            if (StrUtil.isBlank(level)) {
//                continue;
//            } else if (rainLevels.containsKey(level)) {
//                ((ArrayList<Object>) rainLevels.get(level).get("latAndLong")).add(createRainLiveGis(item));
//            }
//        }
//
//        // 将所有数据添加到 allData 中
//        ArrayList<Object> allData = new ArrayList<>(rainLevels.values());
//
//        ajaxResult.put("data", allData)
        if (CollectionUtil.isEmpty(data)){
            throw new MyRuntimeException("暂无数据", 500);
        }
        Set<RainLiveGis> rainLiveGisList = new HashSet<>();
        for (RainLiveWithCoordinate d : data) {
            BigDecimal lon = d.getLon();
            BigDecimal lat = d.getLat();
            if (lon == null || lat == null) {
                continue;//坐标为空直接跳过
            }
            rainLiveGisList.add(createRainLiveGis(d,timeType));
        }
        return ajaxResult.put("data",rainLiveGisList);
    }

    /**
     * 气温实时分布GIS图数据
     * @param county
     * @param town
     * @return
     */
    @Override
    public AjaxResult getTemperatureLiveGisData(String county, String town,String type) {
        AjaxResult ajaxResult = new AjaxResult();
        if (!TEMLIST.contains(type)) {
            return AjaxResult.error("类型参数错误");
        }
        Set<TemperatureLiveGis> gis = new HashSet<>();
        List<TemperatureLiveWithCoordinate> data = temperatureLiveMapper.getTemperatureLiveGisData(county, town);

        if (CollectionUtil.isEmpty(data)){
            return AjaxResult.error("暂无数据");
        }
        for (TemperatureLiveWithCoordinate d : data) {
            BigDecimal lon = d.getLon();
            BigDecimal lat = d.getLat();
            if (lon == null || lat == null) {
                continue;
            }
            TemperatureLiveGis temperatureLiveGis = new TemperatureLiveGis();
            temperatureLiveGis.setCounty(d.getSzx());
            temperatureLiveGis.setTown(d.getTownship());
            temperatureLiveGis.setWsId(d.getWsId());
            temperatureLiveGis.setWsName(d.getZm());
            temperatureLiveGis.setCoordinates(Arrays.asList(lon, lat));
            temperatureLiveGis.setTemperature(getTemperatureByTimeType(type,d));
            gis.add(temperatureLiveGis);
        }
        return ajaxResult.put("data",gis);
    }

    @Override
    public AjaxResult getRainfallForecast1hGis(String county,String user) {
        Set<Rain1hWithCoordinate> list = rain1hYbMapper.getRainfallForecast1hGis(county,user);
        ArrayList<Rain1hGis> rain1hGis = new ArrayList<>();
        for (Rain1hWithCoordinate r : list) {
            BigDecimal lon = r.getLon();
            BigDecimal lat = r.getLat();
            if (lon == null || lat == null) {
                continue;
            }
            Rain1hGis gis = new Rain1hGis();
            gis.setCoordinates(Arrays.asList(lon, lat));
            gis.setCounty(r.getCounty());
            gis.setWsId(r.getWsId());
            gis.setWsName(r.getWsName());
            gis.setRainFall(r.getRainFall());
            rain1hGis.add(gis);
        }
        return new AjaxResult().put("data",rain1hGis);
    }

    @Override
    public void getPicBySmb(String type) {

    }

    public BigDecimal getTemperatureByTimeType(String type, TemperatureLive temperatureLive) {
        BigDecimal dtzg = temperatureLive.getDtzg();
        BigDecimal dtzd = temperatureLive.getDtzd();
        switch (type){
            case "minute":
                return temperatureLive.getDqqw();
            case "min":
                return dtzd;
            case "max":
                return dtzg;
            case "subtract":
                Temperature24hVal temperature24hVal = temperature24hValMapper.getOneBySid(temperatureLive.getWsId());
                if (temperature24hVal == null) {
                    return null;
                }
                return temperature24hVal.getTemperatureChange24h();
        }
        return null;
    }
    private RainLiveGis createRainLiveGis(RainLiveWithCoordinate rainLive,String timeType){
        RainLiveGis rainLiveGis = new RainLiveGis();
        rainLiveGis.setRainFall(getRainFallByTimeType(timeType,rainLive));
        rainLiveGis.setCounty(rainLive.getCounty());
        rainLiveGis.setTown(rainLive.getTown());
        rainLiveGis.setWsId(rainLive.getWsId());
        rainLiveGis.setWsName(rainLive.getWsName());
        rainLiveGis.setRainLevel(rainLive.getRainLevel());
        rainLiveGis.setCoordinates(Arrays.asList(rainLive.getLon(),rainLive.getLat()));
        return rainLiveGis;

    }
    /**
     * 根据时间类型获取字段获取器。
     *
     * @param timeType 时间类型
     * @return 对应的字段获取器
     */
    private BigDecimal getRainFallByTimeType(String timeType,RainLive rainLive) {
        switch (timeType){
            case "1h":
                return rainLive.getRain1h();
            case "2h":
                return rainLive.getRain2h();
            case "3h":
                return rainLive.getRain3h();
            case "6h":
                return rainLive.getRain6h();
            case "12h":
                return rainLive.getRain12h();
            case "24h":
                return rainLive.getRain24h();
        }
        throw new MyRuntimeException("暂不支持此时间类型！", 500);
    }
    /**
     * 气温分段统计
     * @param
     * @return
     */
    private Map<String, Object>  FractionaltemperatureStatistics(List<TemperatureLiveGis> list) {
        HashMap<String, Object> map = new HashMap<>();
        if (CollectionUtil.isEmpty(list)){
            return (Map<String, Object>) map.put("massage","暂无数据");
        }
        int rain0 = 0, rain4_9 = 0,rain9_9 = 0,rain19_9 = 0,rain20 = 0;
        for (TemperatureLiveGis s : list) {
            BigDecimal temp = s.getTemperature();
            if (temp.compareTo(threshold0) < 1) {
                rain0++;
            } else if (temp.compareTo(threshold4_9) < 1 && temp.compareTo(threshold0) > -1) {
                rain4_9++;
            } else if (temp.compareTo(threshold9_9) < 1 && temp.compareTo(threshold4_9) > -1) {
                rain9_9++;
            } else if (temp.compareTo(threshold19_9) < 1 && temp.compareTo(threshold9_9) > -1) {
                rain19_9++;
            } else if (temp.compareTo(threshold20) > -1) {
                rain20++;
            }
        }
        map.put("temp0",rain0);
        map.put("temp4_9",rain4_9);
        map.put("temp9_9",rain9_9);
        map.put("temp19_9",rain19_9);
        map.put("temp20",rain20);
        return map;
    }

    /**
     * 根据时间获得相应的温度
     * @param stationList
     * @param time
     * @return
     */
    private Map<String, BigDecimal> getTemperatureByTime(List<Station> stationList, String time,String begin,String end) {
        checkTimeParam(time);
        HashMap<String, BigDecimal> result = new HashMap<>();
        if (time.equals("minute")) {
            stationList.forEach(s -> {
                List<TemperatureLive> liveList = temperatureLiveMapper.selectList(new LambdaQueryWrapper<TemperatureLive>()
                        .eq(TemperatureLive::getZm, s.getSname())
                         .between(TemperatureLive::getTime,begin,end)
                        .orderByDesc(TemperatureLive::getUpdateTime));
                if(CollectionUtil.isEmpty(liveList)){
                    result.put(s.getSname(),null);
                }else {
                    TemperatureLive temperatureLive = liveList.get(0);
                    result.put(s.getSname(), temperatureLive.getDqqw());
                }
            });
            return sortByValue(result);
        }
        //根据每个station的名称从address-jmz表中查出他的所在镇市，再利用镇市到24小时与报表中查询相关气温信息
        stationList.forEach(s -> {
            String sid = s.getSid();
            String sname = s.getSname();
            Station station = stationMapper.getStationHomePlace(sid);
            if (station == null) {
                result.put(sname, null);
            } else {
                    String town = station.getTown();
                List<WeatherForecast> weatherForecasts = weatherForecastMapper.selectList(
                        new LambdaQueryWrapper<WeatherForecast>()
                                .eq(WeatherForecast::getTownship, town)
                                .between(WeatherForecast::getDate, begin, end)
                                .orderByAsc(WeatherForecast::getDate));
                    if (CollectionUtil.isEmpty(weatherForecasts)) {
                        result.put(sname, null);
                    }else {
                        WeatherForecast forecast = weatherForecasts.get(0);
                        List<String> strings = Arrays.asList(forecast.getAirTemperature().split(","));
                        Integer numbers = getNumbers(time);
                        result.put(sname, new BigDecimal(strings.get(numbers - 1)));
                    }
                }
        });
        return sortByValue(result);
    }

    private Integer getNumbers(String content) {
        Pattern pattern = Pattern.compile("\\d+");
        Matcher matcher = pattern.matcher(content);
        String result = "";
        while (matcher.find()) {
            result = result + matcher.group(0) + ",";
        }
        result = result.replaceAll("\\,$", "");// 去掉最后一个逗号
        return Integer.valueOf(result);
    }

    /**
     * 检查时间是否为规定的时间
     * @param time
     */
    private void checkTimeParam(String time) {
        if(!TIMELIST.contains(time)){
            throw new MyRuntimeException("时间参数错误", 400);
        }
    }

    /**
     * 分段统计降雨量
     * @param rainfallStatistics
     * @return
     */
    //优化后速度提升10倍多，1.15S->81Ms
    private Map<String, Object> FractionalRainfallStatistics(List<RainLiveGis> rainfallStatistics) {
        int rain9_9 = 0, rain24_9 = 0,rain49_9 = 0,rain99_9 = 0,rain100 = 0;
        for (RainLiveGis s : rainfallStatistics) {
            BigDecimal rain = s.getRainFall();
            if(rain == null){
                continue;
            }
            if (rain.compareTo(threshold9_9) < 1) {
                rain9_9++;
            } else if (rain.compareTo(threshold24_9) < 1 && rain.compareTo(threshold9_9) > -1) {
                rain24_9++;
            } else if (rain.compareTo(threshold49_9) < 1 && rain.compareTo(threshold24_9) > -1) {
                rain49_9++;
            } else if (rain.compareTo(threshold99_9) < 1 && rain.compareTo(threshold49_9) > -1) {
                rain99_9++;
            } else if (rain.compareTo(threshold100) > -1) {
                rain99_9++;
            }
        }
        HashMap<String, Object> map = new HashMap<>();
        map.put("rain9_9",rain9_9);
        map.put("rain24_9",rain24_9);
        map.put("rain49_9",rain49_9);
        map.put("rain99_9",rain99_9);
        map.put("rain100",rain100);
        return map;
    }

    /**
     * 雨量统计总降雨量
     * @param rainfallAndForecast
     * @return
     */
    public List<RainLiveGis> getRainfallStatistics(List<RainLiveAndForecast> rainfallAndForecast, String time) {
        checkTimeParam(time);
//        HashMap<String, BigDecimal> map = new HashMap<>();
        List<RainLiveGis> list = new ArrayList<>();
        // 构建一个映射关系，根据时间范围确定需要哪些降雨量字段
        Map<String, Function<RainLiveAndForecast, BigDecimal>> timeToFunctionMap = Map.of(
                "1h", RainLiveAndForecast::getRain1h,
                "3h", RainLiveAndForecast::getRain3h,
                "6h", RainLiveAndForecast::getRain6h,
                "12h", RainLiveAndForecast::getRain12h,
                "24h", RainLiveAndForecast::getRain24h,
                "minute", RainLiveAndForecast::getRainMinute
        );

        Function<RainLiveAndForecast, BigDecimal> function = timeToFunctionMap.getOrDefault(time, RainLiveAndForecast::getRain1h);

        rainfallAndForecast.forEach(rain -> {
            RainLiveGis rainLiveGis = new RainLiveGis();
            BeanUtils.copyProperties(rain,rainLiveGis);
            rainLiveGis.setRainFall(function.apply(rain));
            rainLiveGis.setCoordinates(Arrays.asList(rain.getLon(),rain.getLat()));
            list.add(rainLiveGis);
        });

        return list;
    }

    /**
     * 根据map的vlue值排序
     * @param map
     * @return
     * @param <K>
     * @param <V>
     */
    public <K, V extends Comparable<? super V>> Map<K, V> sortByValue(Map<K, V> map) {
        Map<K, V> result = new LinkedHashMap<>();
        Collection<V> values = map.values();
        for (V value : values) {
            if(value == null){//为空直接返回不做排序
                return result;
            }
        }
        map.entrySet().stream()
                .sorted(Map.Entry.<K, V>comparingByValue()
                        .reversed()).forEachOrdered(e -> result.put(e.getKey(), e.getValue()));
        return result;
    }


    /**
     *
     * @param clazz
     * @param county 区县
     * @param wsId 观测点id
     * @param fuc 字段1 对应county
     * @param fuc1 字段2 对应wsid
     * @param pageQuery 分页参数
     * @param customSqlSegment 增加的条件
     * @param wsIdList 观测点id集合
     * @return
     * @param <T>
     */
    private <T> PageResult getPagedData(Class<T> clazz, String county,String wsId,SFunction<T, ?> fuc,SFunction<T, ?> fuc1,
                                        PageQuery pageQuery, String customSqlSegment,List<String> wsIdList, Boolean isTravel) {
        PageHelper.startPage(pageQuery.getPageNum(), pageQuery.getPageSize());
        List<T> list = new ArrayList<>();
        // 构建查询条件
        if(CollectionUtil.isEmpty(wsIdList) && isTravel){
            // 根据wsIdList查询数据 如果观测点id集合为空，则直接返回
            return getPageResult(list);
        }
        LambdaQueryWrapper<T> queryWrapper = new LambdaQueryWrapper<T>()
                // 如果区县不为空，则按区县筛选
                .eq(StrUtil.isNotBlank(county),fuc, county)
                .eq(StrUtil.isNotBlank(wsId),fuc1, wsId)
                .in(CollectionUtil.isNotEmpty(wsIdList),fuc1, wsIdList)
                // 添加自定义SQL片段
                .apply(customSqlSegment)
                // 按指定字段升序排列
                .orderByAsc(fuc);

        // 获取Mapper实例
        BaseMapper<T> mapper = getMapperForClass(clazz);
        list = mapper.selectList(queryWrapper);

        return getPageResult(list);
    }

    private <T> BaseMapper<T> getMapperForClass(Class<T> clazz) {
        //获取对应的Mapper实例
        String mapperName = clazz.getName() + "Mapper";
        String[] split = mapperName.split("\\.");
        String beanName = split[split.length - 1];
        BaseMapper<T> bean = (BaseMapper<T>) applicationContext.getBean(beanName);
        if (bean == null){
            throw new UnsupportedOperationException("This method needs to be implemented.");
        }
        return bean;

    }

    private PageResult getPageResult(List list) {
        PageInfo info = new PageInfo<>(list);
        return new PageResult(info.getTotal(), info.getPages(), info.getList());
    }
}
