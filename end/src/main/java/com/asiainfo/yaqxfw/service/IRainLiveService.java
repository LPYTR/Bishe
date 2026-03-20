package com.asiainfo.yaqxfw.service;

import com.asiainfo.yaqxfw.entity.RainLive;
import com.asiainfo.yaqxfw.util.AjaxResult;
import com.baomidou.mybatisplus.extension.service.IService;

import java.math.BigDecimal;

/**
 * <p>
 * 专业专项的栏目 服务类
 * </p>
 *
 * @author kms
 * @since 2022-08-26
 */
public interface IRainLiveService extends IService<RainLive> {

    AjaxResult getDetail(String county, String town);

    AjaxResult getNormalDetail(BigDecimal lon, BigDecimal lat);

    AjaxResult getProfessionalDetail(BigDecimal lon, BigDecimal lat);
}
