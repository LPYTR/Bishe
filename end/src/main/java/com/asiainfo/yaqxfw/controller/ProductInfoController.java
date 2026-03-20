package com.asiainfo.yaqxfw.controller;


import com.asiainfo.yaqxfw.service.IProductInfoService;
import com.asiainfo.yaqxfw.util.AjaxResult;
import com.asiainfo.yaqxfw.util.TokenProvider;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 *
 * @author hjg
 * @since 2024-07-07
 */
@RestController
@RequestMapping("/productInfo")
public class ProductInfoController {


    @Autowired
    private IProductInfoService iProductInfoService;

    /**
     * 闭环查询
     *
     * @return
     */
    @GetMapping("/getList")
    public AjaxResult getList(@Param("type") String type, @Param("countyName") String countyName,
                              @Param("beginTime") String beginTime, @Param("endTime") String endTime) {
        return iProductInfoService.getList(type, countyName, beginTime, endTime);
    }


    /**
     * 闭环详情查询
     *
     * @return
     */
    @GetMapping("/getInfo")
    public AjaxResult getList(@Param("productId") String productId,
                              @Param("county") String county,
                              @Param("town") String town,
                              @Param("telType") String telType,
                              @Param("confirmed") String confirmed,
                              @Param("name") String name,
                              @Param("tel") String tel) {
        return iProductInfoService.getInfo(productId, county, town, telType, confirmed, name, tel);
    }


    /**
     * 闭环率统计
     *
     * @return
     */
    @GetMapping("/getRate")
    public AjaxResult getRate(@Param("type") String type, @Param("countyName") String countyName, @Param("townName") String townName,
                              @Param("beginTime") String beginTime, @Param("endTime") String endTime) {
        return iProductInfoService.getRate(type, countyName, townName, beginTime, endTime);
    }
    /**
     * 平台端闭环率统计
     *
     * @return
     */
    @GetMapping("/getRateHMS")
    public AjaxResult getRateHMS(@Param("type") String type, @Param("countyName") String countyName, @Param("townName") String townName,
                              @Param("beginTime") String beginTime, @Param("endTime") String endTime) {
        return iProductInfoService.getRateHMS(type, countyName, townName, beginTime, endTime);
    }


    /**
     * 闭环外呼
     *
     * @return
     */
    @GetMapping("/callOut")
    public AjaxResult callOut(@Param("tel") String tel, @Param("name") String name, @Param("productId") String productId) {
        return AjaxResult.success().put("data", iProductInfoService.callOut(tel, name, productId));
    }

}

