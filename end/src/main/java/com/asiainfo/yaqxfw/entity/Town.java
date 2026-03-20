package com.asiainfo.yaqxfw.entity;

import java.io.Serializable;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * <p>
 * 
 * </p>
 *
 * @author LinPeng
 * @since 2022-08-12
 */
@ApiModel(value = "Town对象", description = "town实体类")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Town implements Serializable {

    private static final long serialVersionUID = 1L;

    private String town;

    private String city;

    private String county;

}
