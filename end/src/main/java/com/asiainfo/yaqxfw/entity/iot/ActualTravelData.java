package com.asiainfo.yaqxfw.entity.iot;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author Shi
 * @version 1.0
 * @description: 旅游平台实时数据
 * @date 2024/8/21 20:43
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ActualTravelData {
    /**
     * 要素个数
     */
    private Integer elementNum;
    /**
     * 对应在diseater_point_info表中的的dsid
     */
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
     * 温度
     */
    private Double temperature;
    /**
     * 雨量
     */
    private Double rainfall;
    /**
     * 风速
     */
    private Double windSpeed;
    /**
     * 风向
     */
    private Double windDirection;
    /**
     * 时间
     */
    private Date time;
}
