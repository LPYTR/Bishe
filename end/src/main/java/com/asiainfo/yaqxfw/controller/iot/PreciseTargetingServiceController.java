package com.asiainfo.yaqxfw.controller.iot;

import com.asiainfo.yaqxfw.entity.iot.PageQuery;
import com.asiainfo.yaqxfw.entity.iot.QueryStatisticsDto;
import com.asiainfo.yaqxfw.service.iot.PreciseTargetingService;
import com.asiainfo.yaqxfw.util.AjaxResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * @author Shi
 * @version 1.0
 * @description: 精准靶向服务
 * @date 2024/7/6 15:33
 */
@RestController
@RequestMapping("/precisetarget")
@Slf4j
public class PreciseTargetingServiceController {

    @Autowired
    private PreciseTargetingService preciseTargetingService;

    /**
     * 地灾点雨量和山洪危区雨量 对应实体类是RainOfGeology
     * @param county 区县，如：雨城，选填，查询全部则不带改参数
     * @param town 乡镇，选填，查询全部则不带改参数
     * @param type 灾害类别如，地质灾害，山洪灾害，旅游平台不带该参数，旧平台为必穿
     * @param diseaterClass 选填，查询全部则不带改参数，在旧平台中对应更细的灾害类别，如滑坡，山洪沟，在旅游平台对应景区级别如5A
     * @param isTravel 旅游平台传true，旧平台传false为必传
     * @param pageQuery
     * @return
     */
    @GetMapping("/listOfRainOfGeology")
    public AjaxResult RainfallForecastAndReality(@RequestParam(required = false) String county,
                                                 @RequestParam(required = false) String town,
                                                 @RequestParam(required = false) String type,
                                                 @RequestParam(required = false) String diseaterClass,
                                                 @RequestParam(required = false) Boolean isTravel,
                                                 PageQuery pageQuery) {
        log.info("地灾点雨量降水实况和预报数据列表展示");
        return AjaxResult.success(preciseTargetingService.rainOfGeologyList(county, town, type,diseaterClass,pageQuery,isTravel));
    }

    /**
     * 查找隐患点联系人
     * @param disasterId
     * @return
     */
    @GetMapping("/hazardContact/{disasterId}")
    public AjaxResult HazardContact(@PathVariable String disasterId,String type){
        return AjaxResult.success(preciseTargetingService.HazardContactList(disasterId,type));
    }

    /**
     * 雨量预警统计
     * @param queryStatisticsDto
     * @return
     */
    @PostMapping("/rainfallWarningStatistics")
    public AjaxResult RainfallWarningStatistics(@RequestBody QueryStatisticsDto queryStatisticsDto){
        return AjaxResult.success(preciseTargetingService.selectRainfallWarningStatistics(queryStatisticsDto));
    }
}
