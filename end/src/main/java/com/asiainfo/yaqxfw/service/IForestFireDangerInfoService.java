package com.asiainfo.yaqxfw.service;

import com.asiainfo.yaqxfw.entity.ForestFireDangerInfo;
import com.asiainfo.yaqxfw.entity.ProductInfoNew;
import com.asiainfo.yaqxfw.util.AjaxResult;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 服务类
 * </p>
 *
 * @author kms
 * @since 2023-05-08
 */
public interface IForestFireDangerInfoService extends IService<ForestFireDangerInfo> {

    AjaxResult queryCounty();

    AjaxResult queryRiskyArea(String county);

    AjaxResult generateWarn(ProductInfoNew productInfo);

}
