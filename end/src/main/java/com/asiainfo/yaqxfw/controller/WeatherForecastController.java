package com.asiainfo.yaqxfw.controller;

import com.asiainfo.yaqxfw.service.INormalForecastService;
import com.asiainfo.yaqxfw.service.WeatherForecastService;
import com.asiainfo.yaqxfw.util.AjaxResult;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/WeatherForecast")
public class WeatherForecastController {
    @Autowired
    WeatherForecastService weatherForecastService;
    @Autowired
    private INormalForecastService iNormalForecastService;

    /**
     * 24小时天气预报
     * @param township
     * @return
     */
    @GetMapping("list")
    public AjaxResult list(@RequestParam(required = false, value = "township") String township) {
//        @RequestParam(required = false, value = "county") String county
        return weatherForecastService.List(township);
    }

    /**
     * 7天气象预测
     *
     * @return
     */
    @GetMapping("/sevenList")
    public AjaxResult getNormalForecast(@Param("county") String county) {
        return weatherForecastService.getNormalForecast(county);
    }
    /**
     * 30天气象预测
     *
     * @return
     */
    @GetMapping("/thirtyList")
    public AjaxResult getthirtyList(@Param("county") String county) {
        AjaxResult ajaxResult = weatherForecastService.getthirtyList(county);
        System.out.println(ajaxResult);
        return ajaxResult;
    }
    /**
     * 行业天气预报
     */
    @GetMapping("/industryName")
    public AjaxResult Industry(@Param("industryName") String industryName){
        AjaxResult industry = weatherForecastService.Industry(industryName);
        return industry;
    }
}
