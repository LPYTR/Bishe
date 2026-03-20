package com.asiainfo.yaqxfw.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 
 * </p>
 *
 * @author kms
 * @since 2023-03-03
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("MANUAL_TASK_DETAIL")
public class ManualTaskDetail implements Serializable {

    private static final long serialVersionUID=1L;

    @TableId(value = "TASK_ID", type = IdType.INPUT)
    private String taskId;

    @TableField("TASK_NAME")
    private String taskName;

    @TableField("TASKDE_ID")
    private String taskdeId;

    @TableField("ENT_ID")
    private String entId;

    @TableField("FC_ID")
    private String fcId;

    @TableField("PRODUCT_ID")
    private String productId;

    @TableField("ACT_TIME")
    private Date actTime;

    @TableField("GET_TIME")
    private Date getTime;

    @TableField("CALLEE")
    private String callee;

    @TableField("CALLEND_REASON")
    private String callendReason;

    @TableField("CALLER")
    private String caller;

    @TableField("DURATION")
    private Integer duration;

    @TableField("STATE")
    private Integer state;

    @TableField("FEEDBACK")
    private Integer feedback;

    @TableField("FEEDBACK_TIME")
    private Date feedbackTime;

    @TableField("CREATE_TIME")
    private Date createTime;


}
