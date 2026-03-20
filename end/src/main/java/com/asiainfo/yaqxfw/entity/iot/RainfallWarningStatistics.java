package com.asiainfo.yaqxfw.entity.iot;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * @author Shi
 * @version 1.0
 * @description: 雨量告警产品发送统计实体
 * @date 2024/7/6 23:02
 */
@Data
@AllArgsConstructor
public class RainfallWarningStatistics {
    //发送者
    private String name;
    //电话
    private String tel;
    //县区
    private String county;
    //镇
    private String town;
    //村
    private String village;
    //种类
    private String type;
    //行业
    private String sgroup;
    //发送时间 sqlserver中的smalldatetime对应java的java.sql.Timestamp，此处应注意
    private Timestamp sendTime;
    //内容
    private String content;
}
