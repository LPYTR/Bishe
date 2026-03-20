package com.asiainfo.yaqxfw.entity;


import cn.hutool.core.date.DateTime;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @author LinPeng
 * @description 地质灾害隐患点降水实体类映射
 * @creteTime 2022/9/2
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class RainOfGeology {
    // 类型
    private String type;
    // id
    private String id;
    // 隐患点名称
    private String dsname;
    // 最近气象站名称
    private String name;
    // 区县
    private String county;
    // 乡镇
    private String town;
    // 村
    private String village;
    // 组
    private String group;
    // 气象站
    private String nameOfStation;
    // 距离
    private BigDecimal distance;
    // qxsid
    private String qxsid;
    // sid
    private String sid;
    //1小时雨量预报
    private BigDecimal rain1hYb;
    // rain_1h_yb
    private BigDecimal rain1h;
    // 2小时预报
    private BigDecimal rain2h;
    // 3小时预报
    private BigDecimal rain3h;
    // 6小时预报
    private BigDecimal rain6h;
    // 12小时预报
    private BigDecimal rain12h;
    // 24小时预报
    private BigDecimal rain24h;
    // 48小时预报
    private BigDecimal rain48h;
    // rain_minute
    private BigDecimal rainMinute;
    // rain_level
    private String rainLevel;
    // tt_yb
    private String ttYb;
}
