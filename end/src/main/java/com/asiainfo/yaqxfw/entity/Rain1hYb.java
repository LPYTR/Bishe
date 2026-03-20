package com.asiainfo.yaqxfw.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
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
@TableName("rain_1h_yb")
@ApiModel(value = "Rain1hYb对象", description = "rain_1h_yb实体类")
@Data
public class Rain1hYb implements Serializable {

    private static final long serialVersionUID = 1L;

    private String sid;

    private BigDecimal rain1hYb;

    private LocalDateTime ttYb;


}
