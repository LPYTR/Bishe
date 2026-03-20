package com.asiainfo.yaqxfw.mapper;

import com.asiainfo.yaqxfw.entity.ALLConfig;
import com.asiainfo.yaqxfw.entity.Config;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
 * <p>
 * 地市编码 Mapper 接口
 * </p>
 *
 * @author kms
 * @since 2022-08-29
 */
public interface ConfigMapper extends BaseMapper<Config> {

    List<ALLConfig> getAllConfigExtendAlarm();

    List<ALLConfig> getAllAlarmConfig();
}
