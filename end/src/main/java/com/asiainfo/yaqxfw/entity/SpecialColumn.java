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
 * 专业专项的栏目
 * </p>
 *
 * @author kms
 * @since 2022-08-25
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
public class SpecialColumn implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 栏目名称
     */
    private String columnName;

    /**
     * 栏目对应的文件识别的字符串，文件名称中的一部分字符
     */
    private String fileName;

    /**
     * 所属行业
     */
    private String industryName;

    /**
     * 状态，1有效，0无效
     */
    private String status;

    /**
     * 增加时间
     */
    private Date insertTime;


}
