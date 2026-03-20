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
 * 消息接收状态表表
 * </p>
 *
 * @author kms
 * @since 2022-07-05
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
public class LogOperation implements Serializable {

    private static final long serialVersionUID=1L;

    /**
     * 日志id,自增序列
     */
    @TableId(value = "log_id", type = IdType.AUTO)
    private Integer logId;

    /**
     * 操作人员电话
     */
    private String logTel;

    /**
     * 请求url
     */
    private String requestUrl;

    /**
     * 接口方法名
     */
    private String method;

    /**
     * 操作模块
     */
    private String opearteModule;

    /**
     * 操作类型
     */
    private String opearteType;

    /**
     * 请求参数明细
     */
    private String requestDetail;

    /**
     * 请求时间
     */
    private Date requestTime;

    /**
     * 返回参数明细
     */
    private String responseDetail;

    /**
     * 返回时间
     */
    private Date responseTime;

    /**
     * 日志记录时间
     */
    private Date insertTime;


}
