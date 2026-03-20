package com.asiainfo.yaqxfw.mapper;

import com.asiainfo.yaqxfw.entity.Rain1hYb;
import com.asiainfo.yaqxfw.entity.RainLive;
import com.asiainfo.yaqxfw.entity.iot.Rain1hWithCoordinate;
import com.asiainfo.yaqxfw.entity.iot.RainLiveAndForecast;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;
import java.util.Set;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author LinPeng
 * @since 2022-08-12
 */
public interface Rain1hYbMapper extends BaseMapper<Rain1hYb> {

    List<RainLiveAndForecast> getRainfallAndForecast(String user,String begin,String end);

    /**
     * 根据站点id获取实时雨量和1小时预报
     * @param qxsidList
     * @return
     */
    List<RainLiveAndForecast> getLiveAndForecastByQxsid(List<String> qxsidList);


    Set<Rain1hWithCoordinate> getRainfallForecast1hGis(String county,String user);
}
