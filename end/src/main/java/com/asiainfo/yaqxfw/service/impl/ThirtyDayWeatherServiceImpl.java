package com.asiainfo.yaqxfw.service.impl;

import com.asiainfo.yaqxfw.entity.ThirtyDayWeather;
import com.asiainfo.yaqxfw.mapper.ThirtyDayWeatherMapper;
import com.asiainfo.yaqxfw.service.ThirtyDayWeatherService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class ThirtyDayWeatherServiceImpl extends ServiceImpl<ThirtyDayWeatherMapper, ThirtyDayWeather> implements ThirtyDayWeatherService {
    @Autowired
    ThirtyDayWeatherMapper thirtyDayWeatherMapper;
    @Override
    public Integer updateAndinsert(ThirtyDayWeather thirtyDayWeather) {
        Integer updatesAndinsert=null;
        ThirtyDayWeather selects = thirtyDayWeatherMapper.selects(thirtyDayWeather);
        if (selects!=null){
            updatesAndinsert = thirtyDayWeatherMapper.updates(thirtyDayWeather);
        }else {
            updatesAndinsert=thirtyDayWeatherMapper.inserts(thirtyDayWeather);
        }
        return updatesAndinsert;
    }
}
