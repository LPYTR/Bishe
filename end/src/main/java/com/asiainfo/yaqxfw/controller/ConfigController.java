package com.asiainfo.yaqxfw.controller;


import com.asiainfo.yaqxfw.service.IConfigService;
import com.asiainfo.yaqxfw.util.AjaxResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * <p>
 * 地市编码 前端控制器
 * </p>
 *
 * @author kms
 * @since 2022-08-29
 */
@RestController
@RequestMapping("/config")
public class ConfigController {


    @Autowired
    private IConfigService iConfigService;


    /**
     * 查询气象服务的栏目
     *
     * @return
     */
    @GetMapping("/listMeteorologicalColumn")
    public AjaxResult listMeteorologicalColumn() {
        return AjaxResult.success().put("data", iConfigService.listColumns("serviceFile"));
    }


    /**
     * 查询预警栏目
     *
     * @return
     */
    @GetMapping("/listAlarmColumn")
    public AjaxResult listAlarmColumn() {
        return AjaxResult.success().put("data", iConfigService.listColumns("alarmFile"));
    }

}

