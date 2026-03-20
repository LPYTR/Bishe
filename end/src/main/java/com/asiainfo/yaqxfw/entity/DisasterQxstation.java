package com.asiainfo.yaqxfw.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.math.BigDecimal;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 
 * </p>
 *
 * @author LinPeng
 * @since 2022-08-12
 */
@TableName("disaster_qxstation")
@ApiModel(value = "DisasterQxstation对象", description = "disaster_qxstation实体类")
@Data
public class DisasterQxstation implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer id;

    private String dsid;

    private String qxsid;

    private BigDecimal distance;

    private String name;

}
