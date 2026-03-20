package com.asiainfo.yaqxfw.service;

import com.asiainfo.yaqxfw.entity.WeatherRadar;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 天气雷达文件详情 服务类
 * </p>
 *
 * @author kms
 * @since 2022-08-26
 */
public interface IWeatherRadarService extends IService<WeatherRadar> {

    List<WeatherRadar> listALL(boolean transMinioUrl);

}
