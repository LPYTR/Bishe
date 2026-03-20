package com.asiainfo.yaqxfw.service;

import com.asiainfo.yaqxfw.entity.ThirtyDayWeather;
import com.baomidou.mybatisplus.extension.service.IService;

public interface ThirtyDayWeatherService extends IService<ThirtyDayWeather> {
   Integer updateAndinsert(ThirtyDayWeather thirtyDayWeather);
}
