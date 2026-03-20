package com.asiainfo.yaqxfw.entity.iot;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * @author Shi
 * @version 1.0
 * @description: 接受分页参数
 * @date 2024/7/6 20:59
 */
@Data
@AllArgsConstructor
public class PageQuery {
    private Integer pageNum;
    private Integer pageSize;
}
