package com.asiainfo.yaqxfw.entity.iot;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author Shi
 * @version 1.0
 * @description: 预警详情
 * @date 2024/8/12 18:29
 */
@Data
public class WarningDetails {
    /**
     * 观测时间
     */
    private Date time;
    /**
     * 温度
     */
    private BigDecimal temperature;
    /**
     * 雨量
     */
    private BigDecimal rainFall;
    /**
     * 风速
     */
    private BigDecimal windSpeed;
    /**
     * 当前风向
     */
    private String windDirection;
    /**
     * 当前湿度
     */
    private BigDecimal humidity;
    /**
     * 入库时间
     */
    private Date updateTime;
    /**
     * 要素个数
     */
    private int elementNum;
}
