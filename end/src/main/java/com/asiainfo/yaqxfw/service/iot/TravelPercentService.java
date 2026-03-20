package com.asiainfo.yaqxfw.service.iot;


import com.asiainfo.yaqxfw.entity.iot.PercentSearchDto;
import com.asiainfo.yaqxfw.entity.iot.TravelPercent;
import com.asiainfo.yaqxfw.util.AjaxResult;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
* @author 86173
* @description 针对表【travel_percent】的数据库操作Service
* @createDate 2024-08-20 14:53:26
*/
public interface TravelPercentService extends IService<TravelPercent> {
    AjaxResult getPercent(PercentSearchDto spotSearchDto);

    AjaxResult LandscapeProbabilityForecast24h(String name);
}
