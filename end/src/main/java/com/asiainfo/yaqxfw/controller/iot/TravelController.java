package com.asiainfo.yaqxfw.controller.iot;

import com.asiainfo.yaqxfw.entity.iot.PercentSearchDto;
import com.asiainfo.yaqxfw.entity.iot.SpotSearchDto;
import com.asiainfo.yaqxfw.service.iot.TravelIndexService;
import com.asiainfo.yaqxfw.service.iot.TravelPercentService;
import com.asiainfo.yaqxfw.util.AjaxResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;


/**
 * @author Shi
 * @version 1.0
 * @description: 旅游平台相关接口
 * @date 2024/8/19 12:57
 */
@RestController
@RequestMapping("/travel")
@Slf4j
public class TravelController {
    @Autowired
    private TravelIndexService travelIndexService;
    @Autowired
    private TravelPercentService travelPercentService;

    /**
     * 获取所有景区
     */
    @GetMapping("/getAllScenicSpot")
    public AjaxResult getAllScenicSpot() {
        return travelIndexService.getAllScenicSpot();
    }

    /**
     * 获取景区指数
     */
    @GetMapping("/getScenicSpotIndex")
    public AjaxResult getScenicSpotIndex(String dsid) {
        return travelIndexService.getScenicSpotIndex(dsid);
    }

    /**
     * 条件查询
     *
     * @param spotSearchDto
     * @return
     */
    @PostMapping("/search")
    public AjaxResult search(@RequestBody SpotSearchDto spotSearchDto) {
        return travelIndexService.search(spotSearchDto);
    }

    /**
     * 气象景观概率
     *
     * @param spotSearchDto
     * @return
     */
    @PostMapping("/getPercent")
    public AjaxResult getPercent(@RequestBody PercentSearchDto spotSearchDto) {
        return travelPercentService.getPercent(spotSearchDto);
    }

    /**
     * 景区天气实况
     */
    @GetMapping("/getActualTravelData")
    public AjaxResult getActualTravelData(String county, String town, String ScenicName, String ScenicClass, String wsId) {
        return travelIndexService.getActualTravelData(county, town, ScenicName, ScenicClass, wsId);
    }

    /**
     * 景观简介
     * @param dsid
     * @param ScenicName
     * @return
     */

    @GetMapping("/introductionOfScenicSpot")
    public AjaxResult IntroductionOfScenicSpot(String dsid,String ScenicName){
        return travelIndexService.IntroductionOfScenicSpot(dsid,ScenicName);
    }

    /**
     * 24小时景观概率预报
     */
    @GetMapping("/LandscapeProbabilityForecast24h")
    public AjaxResult LandscapeProbabilityForecast24h(String name){
        return travelPercentService.LandscapeProbabilityForecast24h(name);
    }

    /**
     * 视频监控
     */
    @GetMapping("/videoMonitoring")
    public AjaxResult videoMonitoring(double lat, double lon,String natType, String transType,String nAudioType,Boolean isList){
        return travelIndexService.videoMonitoring(lat,lon,natType,transType,nAudioType,isList);
    }
}