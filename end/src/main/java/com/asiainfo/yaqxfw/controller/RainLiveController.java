package com.asiainfo.yaqxfw.controller;


import com.asiainfo.yaqxfw.service.IRainLiveService;
import com.asiainfo.yaqxfw.util.AjaxResult;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

/**
 * <p>
 * 雨量实况 前端控制器
 * </p>
 *
 * @author kms
 * @since 2022-08-26
 */
@RestController
@RequestMapping("/rainLive")
public class RainLiveController {


    @Autowired
    private IRainLiveService iRainLiveService;

    /**
     * 查询雨量实况
     *
     * @return
     */
    @GetMapping("/getDetail")
    public AjaxResult getDetail(@Param("county") String county, @Param("town") String town) {
        return iRainLiveService.getDetail(county,town);
    }


    /**
     * 查询天气情况-普通
     *
     * @return
     */
    @GetMapping("/getNormalDetail")
    public AjaxResult getNormalDetail(@Param("lon") BigDecimal lon, @Param("lat") BigDecimal lat) {
        return iRainLiveService.getNormalDetail(lon, lat);
    }


    /**
     * 查询天气情况-专业
     *
     * @return
     */
    @GetMapping("/getProfessionalDetail")
    public AjaxResult getProfessionalDetail(@Param("lon") BigDecimal lon, @Param("lat") BigDecimal lat) {
        return iRainLiveService.getProfessionalDetail(lon, lat);
    }
}

