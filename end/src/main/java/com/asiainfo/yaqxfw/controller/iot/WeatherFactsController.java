package com.asiainfo.yaqxfw.controller.iot;

import com.asiainfo.yaqxfw.entity.LightingPic;
import com.asiainfo.yaqxfw.entity.RainLivePic;
import com.asiainfo.yaqxfw.entity.WeatherRadar;
import com.asiainfo.yaqxfw.entity.iot.PageQuery;
import com.asiainfo.yaqxfw.entity.iot.RainfallDetectionDto;
import com.asiainfo.yaqxfw.entity.iot.TemperatureDetectionDto;
import com.asiainfo.yaqxfw.service.ILightingPicService;
import com.asiainfo.yaqxfw.service.IRainLivePicService;
import com.asiainfo.yaqxfw.service.IRainLiveService;
import com.asiainfo.yaqxfw.service.IWeatherRadarService;
import com.asiainfo.yaqxfw.service.iot.WeatherFactsService;
import com.asiainfo.yaqxfw.util.AjaxResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author Shi
 * @version 1.0
 * @description: 天气实况
 * @date 2024/8/4 14:29
 */
@RestController
@RequestMapping("/weatherfacts")
@Slf4j
public class WeatherFactsController {


    @Autowired
    private WeatherFactsService weatherFactsService;
    @Autowired
    private IWeatherRadarService iWeatherRadarService;
    @Autowired
    private IRainLivePicService iRainLivePicService;
    @Autowired
    private IRainLiveService iRainLiveService;
    @Autowired
    private ILightingPicService iLightingPicService;




    /**
     * 实况统计
     * @param county 区县
     * @param pageQuery 分页参数
     * @return
     */
    @GetMapping("/actualStatistics")
    public AjaxResult ActualStatistics(String county,String wsId,Boolean isTravel, PageQuery pageQuery) {
        return weatherFactsService.getActualStatistics(county,wsId,isTravel,pageQuery);
    }

    /**
     * 天气雷达
     * @return
     */
    @GetMapping("/weatherRadarPic")
    public AjaxResult WeatherRadar(){
        List<WeatherRadar> weatherRadars = iWeatherRadarService.listALL(true);
        return AjaxResult.success().put("data", weatherRadars);
    }

    /**
     * 雨量实况与预报
     * @return
     */
    @GetMapping("/actualRainfallAndForecast")
    public AjaxResult ActualRainfallAndForecast(String user,PageQuery pageQuery){
        return weatherFactsService.getActualRainfallAndForecast(user,pageQuery);
    }

    /**
     * 雨量检测报警
     * @return
     */
    @PostMapping("/rainfallDetectionAndAlarm")
    public AjaxResult RainfallDetectionAndAlarm(@RequestBody RainfallDetectionDto rainfallDetectionDto){
        return weatherFactsService.rainfallDetectionAndAlarm(rainfallDetectionDto);
    }



    /**
     * 降雨实况图
     * @param county
     * @return
     */
    @GetMapping("/RainLivePic")
    public AjaxResult getPic(@Param("county") String county) {
        List<RainLivePic> pic = iRainLivePicService.getPic(county, true);
        if (pic.size() > 0) {
            return AjaxResult.success().put("data", pic.get(0));
        } else {
            return AjaxResult.error("未查询到数据.");
        }
    }

    /**
     * 实时雨量gis图层
     * @param county
     * @param town
     * @param timeType
     * @return
     */
    @GetMapping("/rainLiveGis")
    public AjaxResult RainLiveGis(String county, String town,String timeType) {
        return weatherFactsService.getRainLiveGisData(county,town,timeType);
    }

    /**
     * 气温GIS图层
     * @param county
     * @param town
     * @return
     */
    @GetMapping("/temperatureLiveGis")
    public AjaxResult TemperatureLiveGis(String county, String town,String type) {
        return weatherFactsService.getTemperatureLiveGisData(county,town,type);
    }

    /**
     * 查询雨量实况
     *
     * @return
     */
    @GetMapping("/checkRainfall")
    public AjaxResult CheckRainfall(@Param("county") String county, @Param("town") String town) {
        return iRainLiveService.getDetail(county,town);
    }

    /**
     * 雨量1小时预报分布Gis
     */
    @GetMapping("/rainfallForecast1hGis")
    public AjaxResult RainfallForecast1hGis(@Param("county") String county,String user) {
        return weatherFactsService.getRainfallForecast1hGis(county,user);
    }

    /**
     * 施工现场雨量预报
     * @return
     */
    @GetMapping("/constructionSiteRainfallForecast")
    public AjaxResult ConstructionSiteRainfallForecast(@RequestParam(required = false) String dscalss,
                                                       @RequestParam(required = false) String county,
                                                       @RequestParam(required = false) String town){
        return weatherFactsService.getConstructionSiteRainfallForecast(dscalss,county,town);
    }


    /**
     * 查询雷电图片展示
     *
     * @return
     */
    @GetMapping("/getLightingPic")
    public AjaxResult getPics() {
        List<LightingPic> lightingPics = iLightingPicService.listAll(true);
        return AjaxResult.success().put("data", lightingPics.get(0));
    }

    /**
     * 气温检测预警
     */
    @PostMapping("/temperatureDetectionAndEarlyWarning")
    private AjaxResult TemperatureDetectionAndEarlyWarning(@RequestBody TemperatureDetectionDto temperatureDetectionDto) {
        return weatherFactsService.temperatureDetection(temperatureDetectionDto);
    }

    /**
     * 雨量预警和气温预警的详情
     * @param wsId 站点Id
     * @return
     */
    @GetMapping("/warningDetails")
    public AjaxResult WarningDetails(String wsId){
        return weatherFactsService.getWarningDetails(wsId);
    }

    /**
     * 读取共享文件夹中的文件
     */
    @GetMapping("/getPicBySmb")
    public void getPicBySmb(String type){
        weatherFactsService.getPicBySmb(type);
    }

}
