package com.asiainfo.yaqxfw.controller;


import com.asiainfo.yaqxfw.annotation.Log;
import com.asiainfo.yaqxfw.entity.DisasterPointInfo;
import com.asiainfo.yaqxfw.entity.ProductInfoNew;
import com.asiainfo.yaqxfw.service.IForestFireDangerInfoService;
import com.asiainfo.yaqxfw.util.AjaxResult;
import com.asiainfo.yaqxfw.util.TokenProvider;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 森林火险
 *
 * @author
 * @since 2023-05-08
 */
@RestController
@RequestMapping("/forestInsurance")
@Slf4j
public class ForestFireDangerInfoController {

    @Autowired
    private IForestFireDangerInfoService iForestFireDangerInfoService;

    @Autowired
    private TokenProvider tokenProvider;

    @GetMapping("/queryCounty")
    public AjaxResult queryCounty() {
        log.info("forestInsurance===queryCounty==="+"森林火险预警发布查询区县");
        return iForestFireDangerInfoService.queryCounty();
    }

    @GetMapping("/queryRiskyArea")
    public AjaxResult queryRiskyArea(@RequestParam("county") String county) {
        log.info("forestInsurance===queryRiskyArea==="+"森林火险预警发布查询风险区");
        return iForestFireDangerInfoService.queryRiskyArea(county);
    }

    @PostMapping("/generateWarn")
    @ResponseBody
    @Log(operModule = "生成森林火险预警", operType = "增加数据")
    public AjaxResult generateWarn(ProductInfoNew productInfo) {
        log.info("forestInsurance===generateWarn==="+"生成森林火险预警");
        return iForestFireDangerInfoService.generateWarn(productInfo);
    }

}

