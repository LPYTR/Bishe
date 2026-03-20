package com.asiainfo.yaqxfw.entity.iot;

import com.asiainfo.yaqxfw.entity.RainLive;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author Shi
 * @version 1.0
 * @description:
 * @date 2024/8/15 13:29
 */
@Data
public class RainLiveWithCoordinate extends RainLive {
    private BigDecimal lon;
    private BigDecimal lat;
}
