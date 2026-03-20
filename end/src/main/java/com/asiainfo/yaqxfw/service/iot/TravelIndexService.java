package com.asiainfo.yaqxfw.service.iot;

import com.asiainfo.yaqxfw.entity.iot.SpotSearchDto;
import com.asiainfo.yaqxfw.entity.iot.TravelIndex;
import com.asiainfo.yaqxfw.util.AjaxResult;
import com.baomidou.mybatisplus.extension.service.IService;

public interface TravelIndexService extends IService<TravelIndex> {
    AjaxResult getAllScenicSpot();

    AjaxResult getScenicSpotIndex(String dsid);

    AjaxResult search(SpotSearchDto spotSearchDto);

    AjaxResult getActualTravelData(String county, String town, String scenicName, String scenicClass, String wsId);

    AjaxResult IntroductionOfScenicSpot(String dsid, String scenicName);

    AjaxResult videoMonitoring(double lat1, double lon1,String natType, String transType, String nAudioType,Boolean isList);
}
