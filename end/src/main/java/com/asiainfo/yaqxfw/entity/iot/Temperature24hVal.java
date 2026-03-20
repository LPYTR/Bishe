package com.asiainfo.yaqxfw.entity.iot;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @author Shi
 * @version 1.0
 * @description: 24小时变温
 * @date 2024/8/22 20:08
 */
@TableName(value ="temperature_24h_val")
@Data
public class Temperature24hVal implements Serializable {
    /**
     * 站点id
     */
    @TableId
    private String sid;

    /**
     * 24小时变温
     */
    private BigDecimal temperatureChange24h;

    /**
     * 数据统计时间
     */
    private Date tt;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}