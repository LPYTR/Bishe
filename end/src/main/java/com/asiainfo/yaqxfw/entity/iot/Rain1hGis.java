package com.asiainfo.yaqxfw.entity.iot;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author Shi
 * @version 1.0
 * @description: 1小时雨量预报gis数据
 * @date 2024/8/18 14:45
 */
@Data
public class Rain1hGis {
    /**
     * 县
     */
    private String county;
    /**
     * 区站号
     */
    private String wsId;
    /**
     * 区站名
     */
    private String wsName;
    /**
     * 坐标
     */
    private List<Object> coordinates;
    /**
     * 雨量
     */
    private BigDecimal rainFall;
}
