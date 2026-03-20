package com.asiainfo.yaqxfw.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * <p>
 * 未来7天的各区县的天气预报数据
 * </p>
 *
 * @author kms
 * @since 2022-08-24
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("normal_forecast")
public class NormalForecast implements Serializable {

    private static final long serialVersionUID=1L;

    /**
     * ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 区县名称
     */
    private String county;

    /**
     * 日期
     */
    private String date;

    /**
     * 白天天气
     */
    private String weatherDay;

    /**
     * 夜晚天气
     */
    private String weatherNight;

    /**
     * 最高温度
     */
    private BigDecimal temperatureHighest;

    /**
     * 最低温度
     */
    private BigDecimal temperatureLowest;

    /**
     * 增加时间
     */
    private Date insertTime;
    /**
     * 文件名称
     */
    private String filename;
}
