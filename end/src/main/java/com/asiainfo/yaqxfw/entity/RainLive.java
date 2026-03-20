package com.asiainfo.yaqxfw.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * <p>
 * 雨量实况监控
 * </p>
 *
 * @author kms
 * @since 2022-09-03
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
public class RainLive implements Serializable {

    private static final long serialVersionUID=1L;

    /**
     * 索引序列,json里面的key值
     */
    private String idx;

    /**
     * 区站号
     */
    @TableId(value = "ws_id", type = IdType.AUTO)
    private String wsId;

    /**
     * 区站号
     */
    private String wsName;

    /**
     * 所在县
     */
    private String county;

    /**
     * 所在镇
     */
    private String town;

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
     * 降水量级(24小时)
     */
    private String rainLevel;

    /**
     * 采集时间
     */
    private String time;

    /**
     * 增加时间或修改时间
     */
    private Date updateTime;


}
