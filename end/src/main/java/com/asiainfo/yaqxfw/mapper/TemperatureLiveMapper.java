package com.asiainfo.yaqxfw.mapper;

import com.asiainfo.yaqxfw.entity.TemperatureLive;
import com.asiainfo.yaqxfw.entity.iot.TemperatureLiveWithCoordinate;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * <p>
 * 气温实况 Mapper 接口
 * </p>
 *
 * @author kms
 * @since 2022-09-01
 */
@Component("TemperatureLiveMapper")
public interface TemperatureLiveMapper extends BaseMapper<TemperatureLive> {
    /**
     * 获取经纬度和温度信息
     * @param county
     * @param town
     * @return
     */
    List<TemperatureLiveWithCoordinate> getTemperatureLiveGisData(String county, String town);

    /**
     * 获取指定景点信息
     * @param wsId
     * @return
     */
    List<TemperatureLiveWithCoordinate> getTemperatureLiveGisDataTravel(String wsId);
}
