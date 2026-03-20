package com.asiainfo.yaqxfw.controller;


import com.asiainfo.yaqxfw.service.INormalForecastService;
import com.asiainfo.yaqxfw.util.AjaxResult;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * <p>
 * 未来7天的各区县的天气预报数据 前端控制器
 * </p>
 *
 * @author kms
 * @since 2022-08-24
 */
@RestController
@RequestMapping("/normalForecast")
public class NormalForecastController {


    @Autowired
    private INormalForecastService iNormalForecastService;

    /**
     * 获取图文列表信息
     *
     * @return
     */
    @GetMapping("/list")
    public AjaxResult getNormalForecast(@Param("county") String county) {
        return iNormalForecastService.getNormalForecast(county);
    }

}

