package com.asiainfo.yaqxfw.service;

import com.asiainfo.yaqxfw.entity.MeteorologicalList;
import com.asiainfo.yaqxfw.util.AjaxResult;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 专业专项的列表 服务类
 * </p>
 *
 * @author kms
 * @since 2022-08-29
 */
public interface IMeteorologicalListService extends IService<MeteorologicalList> {

    AjaxResult getList(String name, String county, String beginTime, String endTime, int hours);

}
