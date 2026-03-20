package com.asiainfo.yaqxfw.entity.iot;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author Shi
 * @version 1.0
 * @description: 景区所有信息
 * @date 2024/8/19 14:40
 */
@Data
public class ScenicSpotInfo{
    private String dsid;
    /**
     * 景区名称
     */
    private String ScenicName;
    /**
     * 景区观测点名称
     */
    private String wsName;
    /**
     * 景区观测点id
     */
    private String wsId;
    /**
     * 景区类别
     */
    private String ScenicClass;
    /**
     * 景区指数
     */
    private List<TravelIndex> travelIndexList;
    /**
     * 经度
     */
    private BigDecimal lon;
    /**
     * 纬度
     */
    private BigDecimal lat;
    /**
     * 县
     */
    private String county;
    /**
     * 镇
     */
    private String town;
    /**
     * 降雨信息
     */
    private RainLiveWithCoordinate rainLiveWithCoordinate;
    /**
     * 气温信息
     */
    private TemperatureLiveWithCoordinate temperatureLiveWithCoordinate;
}
