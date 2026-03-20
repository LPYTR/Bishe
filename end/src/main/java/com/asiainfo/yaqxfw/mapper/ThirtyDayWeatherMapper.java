package com.asiainfo.yaqxfw.mapper;

import com.asiainfo.yaqxfw.entity.ThirtyDayWeather;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ThirtyDayWeatherMapper extends BaseMapper<ThirtyDayWeather> {
    Integer inserts(@Param("data") ThirtyDayWeather thirtyDayWeather);
    Integer updates(@Param("data") ThirtyDayWeather thirtyDayWeather);
    ThirtyDayWeather selects(@Param("data") ThirtyDayWeather thirtyDayWeather);
    List<String>  elementNames(String county);
}
