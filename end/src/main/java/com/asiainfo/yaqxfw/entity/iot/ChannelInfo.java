package com.asiainfo.yaqxfw.entity.iot;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
/**
 * @author Shi
 * @version 1.0
 * @description: 通道列表信息
 * @date 2024/8/23 16:27
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ChannelInfo {
    /**
     * 通道id
     */
    private String citId;
    /**
     * 设备id
     */
    private String dbId;
    /**
     * 通道名称
     */
    private String citChannelname;
    /**
     * 通道类型(1枪机、2球机、3带镜头枪机 500.AI设备)
     */
    private Integer channeltype;
    private String channelcode;
    private String citStandarGBCode;
    private BigDecimal longitude;
    private BigDecimal latitude;
    private String playUrl;
    private Boolean highFlag;
    /**
     * 组织id
     */
    private String toiId;
    /**
     * 通道状态 0离线 1在线
     */
    private Integer channelstatus;
    /**
     * 通道IP
     */
    private String channelip;
    /**
     * 通道端口
     */
    private Integer channelport;
    /**
     * 安装地址
     */
    private String citAddress;
    private Integer citChannelnum;
    /**
     * 室内室外属性(1、室内;2、室外)
     */
    private String roomType;
    /**
     * 是否共享通道 1:可以共享，0：不可以共享
     */
    private Integer citShare;
    /**
     * 是否开通业务 1:开通业务，0：未开通业务
     */
    private Integer citBusiness;
    private String citBrand;
    private String citModel;
    private String ptId;
    private String publicIp;
    private Integer publicPort;
    private String mac;
    /**
     * 保密属性(1、涉密、0、非涉密)
     */
    private Boolean secrecy;

}