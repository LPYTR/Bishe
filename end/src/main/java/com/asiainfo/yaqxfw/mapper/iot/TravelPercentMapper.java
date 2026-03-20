package com.asiainfo.yaqxfw.mapper.iot;

import com.asiainfo.yaqxfw.entity.iot.SpotPercentInfo;
import com.asiainfo.yaqxfw.entity.iot.TravelPercent;
import com.asiainfo.yaqxfw.entity.iot.TravelPercent24hour;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Set;

/**
* @author 86173
* @description 针对表【travel_percent】的数据库操作Mapper
* @createDate 2024-08-20 14:53:26
* @Entity .entity/iot.TravelPercent
*/
@Mapper
public interface TravelPercentMapper extends BaseMapper<TravelPercent> {
    /**
     * 气象景观条件查询
     * @param begin
     * @param end
     * @param jsid
     * @param label
     * @param type
     * @return
     */
    List<SpotPercentInfo> getPercent(String begin, String end, String jsid, String label,String type);

    /**
     * 24小时景观概率预报
     * @param name
     * @return
     */
    List<TravelPercent24hour> LandscapeProbabilityForecast24h(String name);
}




