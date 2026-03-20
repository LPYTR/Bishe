package com.asiainfo.yaqxfw.entity.iot;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @author Shi
 * @version 1.0
 * @description: 雨量实况和预报
 * @date 2024/8/9 19:44
 */
@Data
public class RainLiveAndForecast implements Serializable {
    private static final long serialVersionUID=1L;

    /**
     * 区站号
     */
    @TableId(value = "ws_id", type = IdType.AUTO)
    private String wsId;
    /**
     * 经度
     */
    private BigDecimal lon;
    /**
     * 纬度
     */
    private BigDecimal lat;
    /**
     * 海拔
     */
    private BigDecimal altitude;
    /**
     * 要素个数
     */
    private int elementNum;
    /**
     * 区站名称
     */
    private String wsName;

    /**
     * 所在县
     */
    private String county;

    /**
     * rain_1h
     */
    private BigDecimal rain1h;

    /**
     * rain_2h
     */
    private BigDecimal rain2h;

    /**
     * rain_3h
     */
    private BigDecimal rain3h;

    /**
     * rain_6h
     */
    private BigDecimal rain6h;

    /**
     * rain_12h
     */
    private BigDecimal rain12h;

    /**
     * rain_24h
     */
    private BigDecimal rain24h;

    /**
     * rain_48h
     */
    private BigDecimal rain48h;

    /**
     * rain_minute
     */
    private BigDecimal rainMinute;


    /**
     * rain_1h_yb
     */
    private BigDecimal rain1hYb;

    /**
     * 降水量级(24小时)
     */
    private String rainLevel;

    /**
     * 采集时间
     */
    private String time;

    /**
     * 预报时间
     */
    private Date forecastTime;

}
