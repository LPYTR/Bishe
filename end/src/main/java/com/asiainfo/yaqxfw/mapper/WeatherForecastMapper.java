package com.asiainfo.yaqxfw.mapper;

import com.asiainfo.yaqxfw.entity.RainLivePic;
import com.asiainfo.yaqxfw.entity.WeatherForecast;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.json.JSONObject;

import java.util.List;
import java.util.Map;

public interface WeatherForecastMapper extends BaseMapper<WeatherForecast> {
//    WeatherForecast List(@Param("township") String township);
    List<String> lists(String name);
}
