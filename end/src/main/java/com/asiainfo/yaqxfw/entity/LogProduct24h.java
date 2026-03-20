package com.asiainfo.yaqxfw.entity;

import com.alibaba.excel.annotation.ExcelProperty;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 *
 * </p>
 *
 * @author LinPeng
 * @since 2022-08-12
 */
@TableName("log_product_24h")
@ApiModel(value = "LogProduct24h对象", description = "log_product_24h实体类")
@Data
public class LogProduct24h implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer id;

    private String tel;

    private Date confirmTime;

    private String productId;

    private Date smsSendTime;

    private String confirmType;

    @TableField(exist = false)
    private String name;


    @TableField(exist = false)
    private String province;

    @TableField(exist = false)
    private String city;

    @TableField(exist = false)
    private String county;

    @TableField(exist = false)
    private String town;

    @TableField(exist = false)
    private String village;

    @TableField(exist = false)
    private String street;

    @TableField(exist = false)
    private String unit;

    @TableField(exist = false)
    private Integer slevel;

    @TableField(exist = false)
    private String type;

    @TableField(exist = false)
    private String sgroup;

    @TableField(exist = false)
    private String lastServiceTime;


    @TableField(exist = false)
    private Integer serviceCount;

    @TableField(exist = false)
    private String featrueLabel;

    @TableField(exist = false)
    private Integer frequency;

    @TableField(exist = false)
    private String product;

    @TableField(exist = false)
    private String editTime;


    @TableField(exist = false)
    private Boolean productConfirm;

    @TableField(exist = false)
    private String duty;

    @TableField(exist = false)
    private boolean canCall;

}
