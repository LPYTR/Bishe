package com.asiainfo.yaqxfw.entity.iot;

import io.swagger.models.auth.In;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author Shi
 * @version 1.0
 * @description: RTMP视频流播放地址
 * @date 2024/8/23 16:33
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RTMPVedioAddress {
    private String citId;
    private String citChannelname;
    private String dbId;
    private String channeltype;
    private Integer citChannelnum;
    private String channelcode;
    private String playUrl;//流地址
}
