package com.asiainfo.yaqxfw.entity.iot;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author Shi
 * @version 1.0
 * @description: 雨量实时分布GIS图数据
 * @date 2024/8/15 13:18
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RainLiveGis {
    /**
     * 县
     */
    private String county;
    /**
     * 镇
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
     * 降雨级别
     */
    private String rainLevel;
    /**
     * 坐标
     */
    private List<Object> coordinates;
    /**
     * 雨量
     */
    private BigDecimal rainFall;
}

