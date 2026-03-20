package com.asiainfo.yaqxfw.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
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
@TableName("product_info")
@ApiModel(value = "ProductInfo对象", description = "product_info实体类")
@Data
public class ProductInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId
    private String productId;

    private Date productTime;

    private Integer productNumber;

    private String productClass; // 仅用于外呼的类别
    private String productType; // 类别

    private String productContent;

    private String productArea;

    private String productUnit;

    private Date itt;

    private String mark;
}
