package com.asiainfo.yaqxfw.service.iot.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.asiainfo.yaqxfw.entity.iot.*;
import com.asiainfo.yaqxfw.mapper.iot.TravelPercentMapper;
import com.asiainfo.yaqxfw.service.iot.TravelPercentService;
import com.asiainfo.yaqxfw.util.AjaxResult;
import com.asiainfo.yaqxfw.util.DateUtil;
import com.asiainfo.yaqxfw.util.DateUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * @author 86173
 * @description 针对表【travel_percent】的数据库操作Service实现
 * @createDate 2024-08-20 14:53:26
 */
@Service
public class TravelPercentServiceImpl extends ServiceImpl<TravelPercentMapper, TravelPercent>
        implements TravelPercentService {


    @Autowired
    private TravelPercentMapper baseMapper;

    /**
     * 气象景观条件查询
     * @param spotSearchDto
     * @return
     */
    @Override
    public AjaxResult getPercent(PercentSearchDto spotSearchDto) {
        AjaxResult ajaxResult = new AjaxResult();
        List<SpotPercentInfo> list = baseMapper.getPercent(
                spotSearchDto.getBegin(),spotSearchDto.getEnd(),
                spotSearchDto.getJsid(),spotSearchDto.getLabel(),spotSearchDto.getType());
        if(CollectionUtil.isEmpty(list)){
            return AjaxResult.error("未查询到数据");
        }
//        Map<String, List<SpotPercentInfo>> collect = list.stream().collect(Collectors.groupingBy(SpotPercentInfo::getJsid));
//        Set<SpotPercentInfoSmall> data = new HashSet<>();
//        for (SpotPercentInfo info : list) {
//            SpotPercentInfoSmall spotPercentInfoSmall = new SpotPercentInfoSmall();
//            BeanUtil.copyProperties(info, spotPercentInfoSmall);
//            Set<TravelPercentSmall> percentList = new HashSet<>();
//            List<SpotPercentInfo> spotPercentInfos = collect.get(info.getJsid());
//            for (SpotPercentInfo s : spotPercentInfos) {
//                percentList.add(TravelPercentSmall.builder().name(s.getName())
//                        .percent1(s.getPercent1())
//                        .percent2(s.getPercent2())
//                        .percent3(s.getPercent3()).build());
//            }
//            spotPercentInfoSmall.setPercentList(percentList);
//            data.add(spotPercentInfoSmall);
//        }
        ConcurrentHashMap<String, List<SpotPercentInfo>> collect = new ConcurrentHashMap<>();
        Set<SpotPercentInfoSmall> data = new HashSet<>();

        for (SpotPercentInfo info : list) {
            String jsid = info.getJsid();
            collect.computeIfAbsent(jsid, k -> new ArrayList<>()).add(info);
        }
        for (SpotPercentInfo info : list) {
            String jsid = info.getJsid();

            SpotPercentInfoSmall spotPercentInfoSmall = new SpotPercentInfoSmall();
            BeanUtil.copyProperties(info, spotPercentInfoSmall);
            //构造时间
            List<Date> dateList = new ArrayList<>();
            Date tt1 = info.getTt1();
            dateList.add(tt1);
            for (int i = 1; i < 3; i++) {
                dateList.add(DateUtils.addDays(tt1,i));
            }
            spotPercentInfoSmall.setDateList(dateList);
            Set<TravelPercentSmall> percentList = new HashSet<>();
            // 直接使用collect中的信息构建percentList
            List<SpotPercentInfo> spotPercentInfos = collect.get(jsid);
            for (SpotPercentInfo s : spotPercentInfos) {
                percentList.add(TravelPercentSmall.builder()
                        .name(s.getName())
                        .percent1(s.getPercent1())
                        .percent2(s.getPercent2())
                        .percent3(s.getPercent3())
                        .build());
            }

            spotPercentInfoSmall.setPercentList(percentList);
            data.add(spotPercentInfoSmall);
        }

        return ajaxResult.put("list",data);
    }

    /**
     * 24小时景观概率预报
     * @param name
     * @return
     */
    @Override
    public AjaxResult LandscapeProbabilityForecast24h(String name) {
        List<TravelPercent24hour> list = baseMapper.LandscapeProbabilityForecast24h(name);
        if(CollectionUtil.isEmpty(list)){
            return AjaxResult.error("暂无数据");
        }
        List<TravelPercent24hourInfo> data = new ArrayList<>();
        for (TravelPercent24hour t : list) {
            //构造时间
            Calendar instance = Calendar.getInstance();
            instance.setTime(t.getDate());
            List<String> dates=new ArrayList<>();
            for (int i = 0; i < 24; i++) {
                String hh = new SimpleDateFormat("HH:mm").format(instance.getTime());
                dates.add(hh);
                instance.add(Calendar.HOUR,1);
            }
            TravelPercent24hourInfo info = new TravelPercent24hourInfo();
            BeanUtil.copyProperties(t,info);
            info.setSeacloudsPercent(getDataList(t.getSeacloudsPercent()));
            info.setSnowPercent(getDataList(t.getSnowPercent()));
            info.setStarPercent(getDataList(t.getStarPercent()));
            info.setSunrisePercent(getDataList(t.getSunrisePercent()));
            info.setDate(dates);
            data.add(info);
        }
        return new  AjaxResult().put("data",data).put("forecastTime",list.get(0).getDate());
    }
    /**
     * 将数据切割为列表
     * @param dataString
     * @return
     */
    private List getDataList(String dataString){
        return  Arrays.asList(dataString.split(","));
    }

}
