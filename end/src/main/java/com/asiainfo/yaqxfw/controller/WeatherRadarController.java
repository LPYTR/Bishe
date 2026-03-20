package com.asiainfo.yaqxfw.controller;


import com.asiainfo.yaqxfw.entity.WeatherRadar;
import com.asiainfo.yaqxfw.service.IWeatherRadarService;
import com.asiainfo.yaqxfw.util.AjaxResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * <p>
 * 天气雷达文件详情 前端控制器
 * </p>
 *
 * @author kms
 * @since 2022-08-26
 */
@RestController
@RequestMapping("/weatherRadar")
public class WeatherRadarController {
    @Autowired
    private IWeatherRadarService iWeatherRadarService;

    /**
     * 查询天气雷达图片展示     *
     * @return
     */
    @GetMapping("/getPics")
    public AjaxResult getPic() {
        List<WeatherRadar> weatherRadars = iWeatherRadarService.listALL(true);
        return AjaxResult.success().put("data", weatherRadars);
    }
}

