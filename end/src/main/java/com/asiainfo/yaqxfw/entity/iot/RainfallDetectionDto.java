package com.asiainfo.yaqxfw.entity.iot;

import lombok.Data;

/**
 * @author Shi
 * @version 1.0
 * @description: 雨量监测与预报参数
 * @date 2024/8/10 14:40
 */
@Data
public class RainfallDetectionDto {
    //电站用户
    private String user;
    //起始时间
    private String begin;
    //结束时间
    private String end;
    //最大降雨量
    private int maxRainFall;
    //时间选择
    private String time;
}
