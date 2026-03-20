package com.asiainfo.yaqxfw.service;

import com.asiainfo.yaqxfw.entity.HumidityLive;
import com.asiainfo.yaqxfw.util.AjaxResult;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 湿度实况 服务类
 * </p>
 *
 * @author kms
 * @since 2022-09-02
 */
public interface IHumidityLiveService extends IService<HumidityLive> {

    AjaxResult getDetail(String county);

    HumidityLive getHumidityLive(String county, String sName);
}
