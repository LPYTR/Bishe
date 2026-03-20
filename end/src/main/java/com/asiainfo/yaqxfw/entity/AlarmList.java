package com.asiainfo.yaqxfw.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * <p>
 * 告警列表
 * </p>
 *
 * @author kms
 * @since 2022-08-30
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
public class AlarmList implements Serializable {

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
    private String alarmName;

    /**
     * 文件类型
     */
    private String alarmCode;

    /**
     * 文件类型编码
     */
    private String levelName;

    /**
     * 文件类型
     */
    private String levelCode;

    /**
     * 动作名称
     */
    private String actionName;

    /**
     * 动作名称编码
     */
    private String actionCode;

    /**
     * 文件类型编码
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
     * 文件全称，用于页面展示
     */
    private String fullName;

    /**
     * 文件在minio中的地址
     */
    private String minioUrl;

    /**
     * 预警的状态，0未解除，1解除
     */
    private String status;

    /**
     * 增加时间
     */
    private Date updateTime;
    /**
     * 发布时间
     */
    private Date fileTime;
    /**
     * 产品期数
     */
    private String fileId;


    /**
     * add by wangxy3 on 20230209
     * 前台提醒状态，为1时为提示状态，正常状态显示
     *              为0时不为提示状态，灰色显示
     */
    private String promptStatus ;
    /**
     * 图标地址
     */
    @TableField(exist = false)
    private List<PicRelaUrl> PicRelaUrl;
    /**
     * 图标地址
     */
    @TableField(exist = false)
    private String url;

}
