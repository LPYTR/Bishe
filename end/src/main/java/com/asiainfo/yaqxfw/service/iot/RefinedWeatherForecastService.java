package com.asiainfo.yaqxfw.service.iot;

import com.asiainfo.yaqxfw.entity.iot.WeatherForestResult;

public interface RefinedWeatherForecastService {

    WeatherForestResult weatherForecast24HList(String town);

    WeatherForestResult weatherForecast7DaysList(String county);

    WeatherForestResult weatherForecast30DaysList(String county);
}
