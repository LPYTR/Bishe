package com.asiainfo.yaqxfw.entity.iot;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author Shi
 * @version 1.0
 * @description:
 * @date 2024/8/12 17:23
 */
@Data
public class StationGfzx {
    private String id;
    /**
     * 站点Id
     */
    private String sid;
    /**
     * 站点名称
     */
    private String sName;
    /**
     * 经度
     */
    private BigDecimal lon;
    /**
     * 纬度
     */
    private BigDecimal lat;
    /**
     * 县
     */
    private String county;
    /**
     * 海拔
     */
    private BigDecimal latitude;
    /**
     * 要素个数
     */
    private int elementNum;;
}
