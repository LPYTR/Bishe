package com.asiainfo.yaqxfw.mapper;

import com.asiainfo.yaqxfw.entity.RainLive;
import com.asiainfo.yaqxfw.entity.Station;
import com.asiainfo.yaqxfw.entity.iot.RainLiveGis;
import com.asiainfo.yaqxfw.entity.iot.RainLiveWithCoordinate;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

/**
 * <p>
 * 雨量实况监控 Mapper 接口
 * </p>
 *
 * @author kms
 * @since 2022-09-01
 */
@Component("RainLiveMapper")
public interface RainLiveMapper extends BaseMapper<RainLive> {
    List<Station> getNearestStation(@Param("lon") BigDecimal lon, @Param("lat") BigDecimal lat);

    Station getStationSid(String sid);

    List<RainLiveWithCoordinate> getRainLiveGisData(String county, String town);

    /**
     * 获取指定站点的雨量实况数据
     * @param wsId
     * @return
     */
    List<RainLiveWithCoordinate> getRainLiveGisDataTravel(String wsId);

    Set<String> getAllWsid();
}
