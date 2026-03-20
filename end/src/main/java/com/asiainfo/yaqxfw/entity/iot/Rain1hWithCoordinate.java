package com.asiainfo.yaqxfw.entity.iot;

import com.asiainfo.yaqxfw.entity.Rain1hYb;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author Shi
 * @version 1.0
 * @description:
 * @date 2024/8/18 14:47
 */
@Data
public class Rain1hWithCoordinate{
    private BigDecimal lon;
    private BigDecimal lat;
    private String county;
    private String wsName;
    private BigDecimal rainFall;
    private String wsId;
}
