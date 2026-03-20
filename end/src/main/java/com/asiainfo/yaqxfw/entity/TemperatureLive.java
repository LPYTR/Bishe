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
 * @since 2022-09-01
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
public class TemperatureLive implements Serializable {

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
     * 当前气温
     */
    private BigDecimal dqqw;

    /**
     * 整点气温
     */
    private BigDecimal zdqw;

    /**
     * 当天最高
     */
    private BigDecimal dtzg;

    /**
     * 昨天最高
     */
    private BigDecimal ztzg;

    /**
     * 前天最高
     */
    private BigDecimal qtzg;

    /**
     * 当天最低
     */
    private BigDecimal dtzd;

    /**
     * 昨天最低
     */
    private BigDecimal ztzd;

    /**
     * 前天最低
     */
    private BigDecimal qtzd;

    /**
     * 当天平均
     */
    private BigDecimal dtpj;

    /**
     * 昨天平均
     */
    private BigDecimal ztpj;

    /**
     * 前天平均
     */
    private BigDecimal qtpj;

    /**
     * 采集时间
     */
    private String time;


    /**
     * 记录增加或修改的时间
     */
    private Date updateTime;


    /**
     * 区站号
     */
    @TableId(value = "ws_id", type = IdType.INPUT)
    private String wsId;

}
