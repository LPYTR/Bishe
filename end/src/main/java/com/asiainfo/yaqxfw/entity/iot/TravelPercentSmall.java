package com.asiainfo.yaqxfw.entity.iot;

import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * @author Shi
 * @version 1.0
 * @description: 缩减版的气象景观
 * @date 2024/8/22 13:00
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TravelPercentSmall implements Serializable {
    /**
     * 预报名称
     */
    private String name;


    /**
     * 概率预报的第一天的概率
     */
    private Integer percent1;

    /**
     * 概率预报的第2天的概率
     */
    private Integer percent2;

    /**
     * 概率预报的第3天的概率
     */
    private Integer percent3;


    private static final long serialVersionUID = 1L;
}
