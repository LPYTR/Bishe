package com.asiainfo.yaqxfw.entity.iot;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @author Shi
 * @version 1.0
 * @description: 旅游指数
 * @date 2024/8/19 13:09
 */
@Data
public class TravelIndex implements Serializable {
    /**
     * 日期
     */
    private Date date;

    /**
     * 指数名称
     */
    @TableId
    private String name;

    /**
     * 对应表【disaster_point_info】中type='文旅场所'的编号字段（dsid）
     */
    private String jsid;

    /**
     * 指数等级
     */
    private Integer level;

    /**
     *内容
     */
    private String content;

    /**
     *景区名称
     */
    private String label;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
