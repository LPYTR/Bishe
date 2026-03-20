package com.asiainfo.yaqxfw.entity.iot;

import lombok.Data;

/**
 * @author Shi
 * @version 1.0
 * @description: 气温检测
 * @date 2024/8/12 13:48
 */
@Data
public class TemperatureDetectionDto {
    //电站用户
    private String user;
    //起始时间
    private String begin;
    //结束时间
    private String end;
    //时间选择
    private String time;
}
