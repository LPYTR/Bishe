package com.asiainfo.yaqxfw.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 告警附件表
 * </p>
 *
 * @author kms
 * @since 2022-09-24
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
public class AlarmListFile implements Serializable {

    private static final long serialVersionUID=1L;

    /**
     * ID
     */
    private Integer id;

    /**
     * 动作类型名称
     */
    private String actionName;

    /**
     * 动作类型编码
     */
    private String actionCode;

    /**
     * 文件在FTP上的名称
     */
    private String fileFtpName;

    /**
     * 文件全称，用于页面展示
     */
    private String fullName;

    /**
     * 文件在minio中的地址
     */
    private String minioUrl;

    /**
     * 增加的时间
     */
    private Date insertTime;


}
