package com.asiainfo.yaqxfw.entity.iot;

import lombok.Data;

/**
 * @author Shi
 * @version 1.0
 * @description: 气象景观条件查询
 * @date 2024/8/20 15:20
 */
@Data
public class PercentSearchDto {
    /**
     * 景区名称
     */
    private String label;
    /**
     * 景区编号
     */
    private String jsid;
    /**
     * 气象类型
     */
    private String type;
    private String begin;
    private String end;
}
