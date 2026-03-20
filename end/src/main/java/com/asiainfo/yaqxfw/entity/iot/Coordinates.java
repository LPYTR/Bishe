package com.asiainfo.yaqxfw.entity.iot;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 经纬度
 */
@Data
@AllArgsConstructor
public
class Coordinates {
    private BigDecimal lon;
    private BigDecimal lat;
}
