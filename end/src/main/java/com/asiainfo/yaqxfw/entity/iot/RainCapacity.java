package com.asiainfo.yaqxfw.entity.iot;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author Shi
 * @version 1.0
 * @description: 精准靶向服务雨量返回对象
 * @date 2024/7/6 18:43
 */
@Data
public class RainCapacity {
    // 隐患点id对应disaster_point_info的dsid 用于查看隐患点联系人
    private String disasterId;
    // 隐患点名称
    private String dsname;
    // 类型
    private String type;
    private String bigType;//大类
    // 区县
    private String county;
    // 乡镇
    private String town;
    // 村
    private String village;
    // 组
    private String street;
    // 最近气象站名称
    private String meteorologicalStation;
    // 距离
    private BigDecimal distance;
    //1小时雨量预报
    private BigDecimal rain1hYb;
    // 2小时预报
    private BigDecimal rain2h;
    // 3小时预报
    private BigDecimal rain3h;
    // 6小时预报
    private BigDecimal rain6h;
    // 12小时预报
    // rain_minute
    private BigDecimal rainMinute;
    // 降雨等级
    private String rainLevel;
    // 1H预报
    private BigDecimal rain1h;
    //预报时间
    private String forecastTime;
    //实况最新时间
    private String lastTime;
}
