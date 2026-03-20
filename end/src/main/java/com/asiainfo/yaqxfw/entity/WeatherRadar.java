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
 * 天气雷达文件详情
 * </p>
 *
 * @author kms
 * @since 2022-08-26
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
public class WeatherRadar implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 文件名称
     */
    private String radarName;

    /**
     * 文件识别的字符串，文件名称中的一部分字符，用于去FTP上下载文件
     */
    private String fileName;

    /**
     * 文件在minio中的地址
     */
    private String minioUrl;

    /**
     * 状态，1有效，0无效
     */
    private String status;

    /**
     * 增加或者修改的时间
     */
    private Date updateTime;

}
