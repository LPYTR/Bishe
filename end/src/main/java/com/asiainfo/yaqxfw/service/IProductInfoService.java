package com.asiainfo.yaqxfw.service;

import com.asiainfo.yaqxfw.entity.ProductInfo;
import com.asiainfo.yaqxfw.util.AjaxResult;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 *
 * @author hjg
 * @since 2024-07-07
 */
public interface IProductInfoService extends IService<ProductInfo> {

    AjaxResult getList(String type, String countyName, String beginTime, String endTime);

    AjaxResult getRate(String telType, String countyName, String townName,String beginTime, String endTime);
    AjaxResult getRateHMS(String telType, String countyName, String townName,String beginTime, String endTime);

    AjaxResult getInfo(String productId, String county, String town, String telType, String confirmed, String name, String tel);

    String callOut(String tel, String name, String productId);
}
