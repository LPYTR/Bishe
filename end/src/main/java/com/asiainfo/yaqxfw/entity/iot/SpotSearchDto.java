package com.asiainfo.yaqxfw.entity.iot;

import lombok.Data;

/**
 * @author Shi
 * @version 1.0
 * @description: 景区条件搜索
 * @date 2024/8/19 17:19
 */
@Data
public class SpotSearchDto {
    /**
     * 区县
     */
    private String county;
    /**
     * 景区名称
     */
    private String scenicName;
    /**
     * 景区类别
     */
    private String scenicClass;
    /**
     * 关键词
     */
    private String keyword;
}
