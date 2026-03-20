package com.asiainfo.yaqxfw.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * <p>
 * 气温实况
 * </p>
 *
 * @author kms
 * @since 2022-09-02
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
public class WindLive implements Serializable {

    private static final long serialVersionUID=1L;

    /**
     * 所在县
     */
    private String szx;

    /**
     * 站名
     */
    private String zm;

    /**
     * 当前风速
     */
    private BigDecimal dqfs;

    /**
     * 当前风向
     */
    private String dqfx;

    /**
     * 整点风速
     */
    private BigDecimal zdfs;

    /**
     * 整点极大风速
     */
    private BigDecimal zdjdfs;

    /**
     * 当天极大风速
     */
    private BigDecimal dtjdfs;

    /**
     * 昨天极大风速
     */
    private BigDecimal ztjdfs;

    /**
     * 前天极大风速
     */
    private BigDecimal qtjdfs;

    /**
     * 采集时间
     */
    private String time;

    /**
     * 增加或修改的时间
     */
    private Date updateTime;


    /**
     * 区站号
     */
    @TableId(value = "ws_id", type = IdType.INPUT)
    private String wsId;


}
