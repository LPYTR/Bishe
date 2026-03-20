package com.asiainfo.yaqxfw.entity.iot;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @author Shi
 * @version 1.0
 * @description: 新的30天天气预报
 * @date 2024/7/10 13:22
 */
@Data
@TableName("normal_forecast30Day")
public class WeatherForeast30Day implements Serializable {
    private static final long serialVersionUID=1L;
    /**
     * ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 预报镇名称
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
