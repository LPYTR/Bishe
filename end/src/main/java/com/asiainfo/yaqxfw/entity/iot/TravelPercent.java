package com.asiainfo.yaqxfw.entity.iot;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;

/**
 * 
 * @TableName travel_percent
 */
@TableName(value ="travel_percent")
@Data
public class TravelPercent implements Serializable {
    /**
     * 插入时间
     */

    private Date tt;

    /**
     * 对应disaterd dsid和travel_index的jsid
     */
    @TableId
    private String jsid;

    /**
     * 预报名称
     */
    private String name;

    /**
     * 概率预报的第一天
     */
    private Date tt1;

    /**
     * 概率预报的第一天的概率
     */
    private Integer percent1;

    /**
     * 概率预报的第2天的概率
     */
    private Integer percent2;

    /**
     * 概率预报的第3天的概率
     */
    private Integer percent3;

    /**
     * 景区名称
     */
    private String label;

    private static final long serialVersionUID = 1L;
}