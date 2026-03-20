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
 * @TableName travel_percent24hour
 */
@TableName(value ="travel_percent24hour")
@Data
public class TravelPercent24hour implements Serializable {
    /**
     * 
     */
    private Integer id;

    /**
     *  景区名称
     */
    private String name;

    /**
     *  出逐小时概率预报
     */
    private String sunrisePercent;

    /**
     * 日落
     */
    private String sunsetPercent;

    /**
     * 云海
     */
    private String seacloudsPercent;

    /**
     * 雪景
     */
    private String snowPercent;
    /**
     * 星空
     */
    private String starPercent;
    /**
     * 
     */
    private String user;

    /**
     * 
     */
    private Date date;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}