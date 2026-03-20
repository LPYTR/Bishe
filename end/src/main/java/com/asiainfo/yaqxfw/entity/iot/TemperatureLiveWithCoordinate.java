package com.asiainfo.yaqxfw.entity.iot;

import com.asiainfo.yaqxfw.entity.TemperatureLive;
import com.asiainfo.yaqxfw.entity.WeatherForecast;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author Shi
 * @version 1.0
 * @description:
 * @date 2024/8/17 20:42
 */
@Data
public class TemperatureLiveWithCoordinate extends TemperatureLive {
    private BigDecimal lon;
    private BigDecimal lat;
    private String township;
    private BigDecimal temperatureChange24h;
}
