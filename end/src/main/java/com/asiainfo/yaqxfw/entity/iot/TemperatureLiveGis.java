package com.asiainfo.yaqxfw.entity.iot;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author Shi
 * @version 1.0
 * @description: 温度实时分布图
 * @date 2024/8/17 20:48
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class TemperatureLiveGis {
    /**
     * 县
     */
    private String county;
    /**
     * 县
     */
    private String town;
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
     * 气温
     */
    private BigDecimal temperature;

}
