package com.asiainfo.yaqxfw.entity;

import com.baomidou.mybatisplus.annotation.TableName;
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
@TableName("tel_sid")
@ApiModel(value = "TelSid对象", description = "tel_sid实体类")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TelSid implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer id;

    private String tel;

    private String sid;


}
