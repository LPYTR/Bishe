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
 * 森林火险10天天气预报
 * </p>
 *
 * @author kms
 * @since 2022-09-26
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
public class ForestList implements Serializable {

    private static final long serialVersionUID=1L;

    /**
     * ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 文件名称
     */
    private String fileName;

    /**
     * 地市名称
     */
    private String countyName;

    /**
     * 文件详细中文名称
     */
    private String showName;

    /**
     * 文件在minio中的地址
     */
    private String minioUrl;

    /**
     * 增加时间
     */
    private Date updateTime;


}
