package com.asiainfo.yaqxfw.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 页面上使用的图片映射关系
 * </p>
 *
 * @author kms
 * @since 2022-09-18
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
public class PicRelaUrl implements Serializable {

    private static final long serialVersionUID=1L;

    /**
     * ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 文件名称
     */
    private String picType;

    /**
     * 文件识别的字符串，文件名称中的一部分字符，用于去FTP上下载文件
     */
    private String level;

    /**
     * 文件名称
     */
    private String picName;


    /**
     * 文件直接访问地址
     */
    @TableField(exist = false)
    private String picUrl;

    /**
     * 增加的时间
     */
    private Date insertTime;


}
