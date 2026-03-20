package com.asiainfo.yaqxfw.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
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
@TableName("log_sms")
@ApiModel(value = "LogSms对象", description = "log_sms实体类")
@Data
public class LogSms implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer id;

    private String smsid;

    private String tel;

    private LocalDateTime smsSendTime;

    private LocalDateTime confirmTime;

    private String smsContent;

    private Integer smsLevel;

    private String confirmer;

    private String userGroup;

}
