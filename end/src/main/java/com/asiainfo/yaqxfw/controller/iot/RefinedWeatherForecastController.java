package com.asiainfo.yaqxfw.controller.iot;

import com.asiainfo.yaqxfw.service.iot.RefinedWeatherForecastService;
import com.asiainfo.yaqxfw.util.AjaxResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Param;
import org.aspectj.weaver.loadtime.Aj;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author Shi
 * @version 1.0
 * @description: 精细化天气预报
 * @date 2024/7/7 19:54
 */
@RestController
@RequestMapping("/weatherforecast")
@Slf4j
public class RefinedWeatherForecastController {

    @Autowired
    private RefinedWeatherForecastService forecastService;


    /**
     * 24小时天气预报
     * @param town
     * @return
     */
    @GetMapping("/weatherforecast24H")
    public AjaxResult WeatherForecast24H(String town){
        return AjaxResult.success(forecastService.weatherForecast24HList(town));
    }

    /**
     * 7天天气预报
     * @param county
     * @return
     */
    @GetMapping("/weatherforecast7Days")
    public AjaxResult WeatherForest7Days(String county){
        return AjaxResult.success(forecastService.weatherForecast7DaysList(county));
    }


    @GetMapping("/weatherforecast30Days")
    public AjaxResult WeatherForest30Days(String county) {
        return AjaxResult.success(forecastService.weatherForecast30DaysList(county));
    }
}
