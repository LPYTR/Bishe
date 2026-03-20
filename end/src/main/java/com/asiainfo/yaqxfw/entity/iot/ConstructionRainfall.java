package com.asiainfo.yaqxfw.entity.iot;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author Shi
 * @version 1.0
 * @description: 施工雨量与预报
 * @date 2024/8/11 17:20
 */
@Data
public class ConstructionRainfall {
    //灾害名称
    private String dsname;
    //灾害类型
    private String dsclass;
    //区县
    private String county;
    //镇
    private String town;
    //村
    private String village;
    //组
    private String street;
    // 站点名称 站点名称
    private String sname;
    // 距离
    private BigDecimal distance;
    //站点编号
    private String qxsid;
    // 雨量实况与预报
    private RainLiveAndForecast rainLiveAndForecast;

}
