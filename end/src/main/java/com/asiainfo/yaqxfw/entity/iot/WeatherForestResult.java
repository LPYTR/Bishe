package com.asiainfo.yaqxfw.entity.iot;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author Shi
 * @version 1.0
 * @description: 返回的气温，降雨量等数据，用于绘图
 * @date 2024/7/7 20:51
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class WeatherForestResult<T> {
    //白天天气 7天
    private List<String> weatherDay;
    //夜晚天气 7天
    private List<String> weatherNight;
    //最高温 7天
    private List<BigDecimal> temperatureHighest;
    //最低温 7天
    private List<BigDecimal> temperatureLowest;
    //平均温度 30天
    private List<String> temperatureAvr;
    //温度 24小时
    private List<String> temperature;
    //降雨量 24小时
    private List<String> rainfall;
    //时间 通用 数据库存储的时间类型不同，采用泛型解决
    private T date;
    private Date collecTime;
}
