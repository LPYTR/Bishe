package com.asiainfo.yaqxfw.service;

import com.asiainfo.yaqxfw.entity.IndustryRelevance;
import com.asiainfo.yaqxfw.util.AjaxResult;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 行业配置 服务类
 * </p>
 *
 * @author kms
 * @since 2022-09-09
 */
public interface IIndustryRelevanceService extends IService<IndustryRelevance> {

    List<IndustryRelevance> listAll(String industryName, boolean containsNoTables);

    AjaxResult getIndustryRainDetail(String industryName);

    AjaxResult getIndustryTemperatureDetail(String industryName);
}
