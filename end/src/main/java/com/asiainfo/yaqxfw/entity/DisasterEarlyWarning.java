package com.asiainfo.yaqxfw.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * @author LinPeng
 * @description 灾害预警实体类
 * @createTime 2022/9/6
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class DisasterEarlyWarning {
    // 姓名
    private String name;
    // 号码
    private String tel;
    // 县区
    private String county;
    // 乡镇
    private String town;
    // 村
    private String village;
    // 种类
    private String type;
    // 行业
    private String sgroup;
    // 发送时间
//    @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss",timezone = "GMT+8") //返回时间类型@DateTimeFormat(pattern=“yyyy-MM-dd HH:mm:ss”) //接收时间类型
    private String smsSendTime;
    // 结束时间
//    @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss",timezone = "GMT+8") //返回时间类型@DateTimeFormat(pattern=“yyyy-MM-dd HH:mm:ss”) //接收时间类型
    private String confirmTime;
    // 内容
    private String smsContent;
}
