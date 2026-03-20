package com.asiainfo.yaqxfw.service;

import com.asiainfo.yaqxfw.entity.ALLConfig;
import com.asiainfo.yaqxfw.entity.Config;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 地市编码 服务类
 * </p>
 *
 * @author kms
 * @since 2022-08-29
 */
public interface IConfigService extends IService<Config> {

    List<Config> listColumns(String fileType);

    List<ALLConfig> getAllConfigExtendAlarm();

    List<ALLConfig> getAllAlarmConfig();


    Config getSingleConfig(String type);
}
