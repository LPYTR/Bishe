package com.asiainfo.yaqxfw.entity.iot;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * 降水短临预警回执实体类
 * @author hjg
 * @since 2024-07-10
 */
@Data
public class RainDisaster implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 姓名
     */
    private String name;

    /**
     * 电话
     */
    private String tel;

    /**
     * 职责
     */
    private String duty;

    /**
     * 区域
     */
    private String county;

    /**
     * 乡镇
     */
    private String town;

    /**
     * 村
     */
    private String village;

    /**
     * 种类
     */
    private String type;

    /**
     * 行业
     */
    private String sgroup;

    /**
     * 单位
     */
    private String zanShiBuZhiDao; // 暂时未知

    /**
     * 确认时间
     */
    private String confirmTime;

    /**
     * 确认方式
     */
    private String confirmType; // 暂时未知

}
