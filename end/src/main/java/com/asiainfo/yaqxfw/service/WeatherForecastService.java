package com.asiainfo.yaqxfw.service;

import com.asiainfo.yaqxfw.entity.WeatherForecast;
import com.asiainfo.yaqxfw.util.AjaxResult;
import com.baomidou.mybatisplus.extension.service.IService;

import java.text.ParseException;

public interface WeatherForecastService  extends IService<WeatherForecast> {
    AjaxResult List(String township);

    AjaxResult getNormalForecast(String county);

    AjaxResult getthirtyList(String county);

    AjaxResult Industry(String Industry);
}
