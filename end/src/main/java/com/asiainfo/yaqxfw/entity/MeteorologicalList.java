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
 * 专业专项的列表
 * </p>
 *
 * @author kms
 * @since 2022-08-29
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
public class MeteorologicalList implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 文件类型
     */
    private String fileName;

    /**
     * 文件类型编码
     */
    private String fileCode;

    /**
     * 地市名称
     */
    private String countyName;

    /**
     * 地市名称编码
     */
    private String countyCode;

    /**
     * 文件在FTP上的名称
     */
    private String fileFtpName;

    /**
     * 文件全称
     */
    private String fullName;


    /**
     * 文件在minio中的地址
     */
    private String minioUrl;


    /**
     * 增加或修改的时间
     */
    private Date updateTime;

    /**
     * add by wangxy3 on 20230209
     * 前台提醒状态，为1时为提示状态，正常状态显示
     *              为0时不为提示状态，灰色显示
     */
    private String promptStatus ;

}
