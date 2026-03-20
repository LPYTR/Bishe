package com.asiainfo.yaqxfw.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 行业配置
 * </p>
 *
 * @author kms
 * @since 2022-09-09
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
public class IndustryRelevance implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 行业名称
     */
    private String industryName;

    /**
     * 行业关联的配置表
     */
    private String relevanceTable;


    /**
     * 查询的条件
     */
    private String conditon;

    /**
     * 增加时间
     */
    private Date insertTime;


}
