package com.asiainfo.yaqxfw.service.iot;

import com.asiainfo.yaqxfw.entity.iot.PageQuery;
import com.asiainfo.yaqxfw.entity.iot.RainfallDetectionDto;
import com.asiainfo.yaqxfw.entity.iot.TemperatureDetectionDto;
import com.asiainfo.yaqxfw.util.AjaxResult;

public interface WeatherFactsService {
    AjaxResult getActualStatistics(String county,String wsId, Boolean isTravel,PageQuery pageQuery);

    AjaxResult getActualRainfallAndForecast(String user,PageQuery pageQuery);

    AjaxResult rainfallDetectionAndAlarm(RainfallDetectionDto rainfallDetectionDto);

    AjaxResult getConstructionSiteRainfallForecast(String dscalss, String county, String town);

    AjaxResult temperatureDetection(TemperatureDetectionDto temperatureDetectionDto);

    AjaxResult getWarningDetails(String wsId);

    AjaxResult getRainLiveGisData(String county, String town, String timeType);

    AjaxResult getTemperatureLiveGisData(String county, String town,String type);

    AjaxResult getRainfallForecast1hGis(String county,String user);

    void getPicBySmb(String type);
}
