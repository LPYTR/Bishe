package com.asiainfo.yaqxfw.util;

import com.alibaba.fastjson.JSON;

import java.util.Base64;
import java.util.Base64.Encoder;

public class MJAuthorization {
    private String appId;
    private String appSecret;
    private Encoder encoder = Base64.getEncoder();

    /**
     * 初始化认证
     * @param appId 试用或开通能力之后分配的appId
     * @param appSecret 试用或开通能力之后分配的appSecret
     */
    public MJAuthorization(String appId, String appSecret) {
        super();
        this.appId = appId;
        this.appSecret = appSecret;
    }

    /**
     * 获取请求头认证信息
     * @return 认证信息
     */
    public String getHeader() {
        MessageHeader messageHeader = new MessageHeader();
        messageHeader.setAppId(appId);
        long time = System.currentTimeMillis();
//        System.err.println(time);
        messageHeader.setTime(time + "");
        String sign = MD5Util.getMD5(appId + appSecret + time);
        messageHeader.setSign(sign);
//        System.err.println(sign);
        String s = JSON.toJSONString(messageHeader);
        return encoder.encodeToString((s.getBytes()));
    }

}
