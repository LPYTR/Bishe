package com.asiainfo.yaqxfw.controller;


import com.asiainfo.yaqxfw.entity.IndustryRelevance;
import com.asiainfo.yaqxfw.service.IIndustryRelevanceService;
import com.asiainfo.yaqxfw.util.AjaxResult;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * <p>
 * 行业配置 前端控制器
 * </p>
 *
 * @author kms
 * @since 2022-09-09
 */
@RestController
@RequestMapping("/industryRelevance")
public class IndustryRelevanceController {

    @Autowired
    private IIndustryRelevanceService iIndustryRelevanceService;

    /**
     * 查询行业列表
     *
     * @return
     */
    @GetMapping("/listAll")
    public AjaxResult listAll() {
        List<IndustryRelevance> industryRelevances = iIndustryRelevanceService.listAll(null, false);
        return AjaxResult.success().put("data", industryRelevances);
    }


    /**
     * 查询行业列表
     *
     * @return
     */
    @GetMapping("/listAllNew")
    public AjaxResult listAllNew() {
        List<IndustryRelevance> industryRelevances = iIndustryRelevanceService.listAll(null, true);
        return AjaxResult.success().put("data", industryRelevances);
    }


    /**
     * 查询行业列表
     *
     * @return
     */
    @GetMapping("/getIndustryRainDetail")
    public AjaxResult getIndustryRainDetail(@Param("industryName") String industryName) {
        return iIndustryRelevanceService.getIndustryRainDetail(industryName);
    }


    /**
     * 查询行业气温
     *
     * @return
     */
    @GetMapping("/getIndustryTemperatureDetail")
    public AjaxResult getIndustryTemperatureDetail(@Param("industryName") String industryName) {
        return iIndustryRelevanceService.getIndustryTemperatureDetail(industryName);
    }
}

