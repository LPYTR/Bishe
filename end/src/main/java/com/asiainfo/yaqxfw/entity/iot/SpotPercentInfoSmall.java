package com.asiainfo.yaqxfw.entity.iot;

import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Set;

/**
 * @author Shi
 * @version 1.0
 * @description:
 * @date 2024/8/22 13:04
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SpotPercentInfoSmall {
    /**
     * 对应disaterd dsid和travel_index的jsid
     */
    private String jsid;
    /**
     * 景区名称
     */
    private String ScenicName;
    /**
     * 景区观测点名称
     */
    private String wsName;
    /**
     * 景区观测点id
     */
    private String wsId;
    /**
     * 景区类别
     */
    private String ScenicClass;
    /**
     * 气象景观
     */
    private Set<TravelPercentSmall> percentList;
    /**
     * 经度
     */
    private BigDecimal lon;
    /**
     * 纬度
     */
    private BigDecimal lat;
    /**
     * 县
     */
    private String county;
    /**
     * 镇
     */
    private String town;
    /**
     * 概率预报的第一天
     */
    private List<Date> dateList;
    /**
     * 插入时间
     */

    private Date tt;
}
