package com.asiainfo.yaqxfw.entity.iot;

import lombok.Data;

/**
 * @author Shi
 * @version 1.0
 * @description: 视频监控的请求头
 * @date 2024/8/23 14:38
 */
@Data
public class VideoHeader {
    private String appId;
    private String time;
    private String sign;
}
