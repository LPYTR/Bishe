package com.asiainfo.yaqxfw.service;

import com.asiainfo.yaqxfw.entity.TemperatureLive;
import com.asiainfo.yaqxfw.util.AjaxResult;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 气温实况 服务类
 * </p>
 *
 * @author kms
 * @since 2022-09-01
 */
public interface ITemperatureLiveService extends IService<TemperatureLive> {

    AjaxResult getDetail(String county);

    TemperatureLive getTemperatureLive(String county, String sName);
}
