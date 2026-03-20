package com.asiainfo.yaqxfw.entity.iot;

import lombok.Data;

import java.util.List;

/**
 * @author Shi
 * @version 1.0
 * @description:
 * @date 2024/8/23 18:27
 */
@Data
public class UrlResponse<T> {
    private String code;
    private String message;
    private List<T> data;
}
