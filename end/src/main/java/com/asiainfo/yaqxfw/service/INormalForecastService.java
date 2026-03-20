package com.asiainfo.yaqxfw.service;

import com.asiainfo.yaqxfw.entity.NormalForecast;
import com.asiainfo.yaqxfw.util.AjaxResult;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 未来7天的各区县的天气预报数据 服务类
 * </p>
 *
 * @author kms
 * @since 2022-08-24
 */
public interface INormalForecastService extends IService<NormalForecast> {

    AjaxResult getNormalForecast(String county);

}
