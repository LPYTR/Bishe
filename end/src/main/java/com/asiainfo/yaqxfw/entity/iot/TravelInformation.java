package com.asiainfo.yaqxfw.entity.iot;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author Shi
 * @version 1.0
 * @description: 景点简介
 * @date 2024/8/22 16:27
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class TravelInformation  implements Serializable {
    /**
     *
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     *
     */
    private String jsid;

    /**
     *
     */
    private String content;

    /**
     *
     */
    private String label;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
    /**
     * 图片路径
     */
    @TableField(exist = false)
    private String url;
}
