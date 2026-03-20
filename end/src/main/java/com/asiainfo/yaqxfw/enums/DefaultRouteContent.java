package com.asiainfo.yaqxfw.enums;

import lombok.Getter;

@Getter
public enum DefaultRouteContent {

    QXSKJC("气象实况监测","1"),
    JZBXFWCP("精准靶向服务产品","2"),
    JXHTQYB("精细化天气预报","3"),
    QXFWCP("气象服务产品","4"),
    ZHXTQYJ("灾害性天气预警","5"),
    BHGL("闭环管理","6"),
    JCXXGL("基础信息管理","7"),
    DLYLBY("短临雨量预报","8"),
    QXFXDJYB("气象风险等级预报","9"),
    ZYZXYB("专业专项预报","10"),
    SLHXYJ("森林火险预报","11"),
    QXYJHYJXH("气象预警与预警信号","12"),
    SLHXQXFXGZ("森林火险气象风险感知","13"),
    TQSKGZ("天气实况感知","14"),
    TQSKJC("天气实况监测","15"),
    LDYLYB("雷达雨量预报", "16");

    private String name;

    private String num;

    public String getName() {
        return name;
    }

    public String getNum() {
        return num;
    }

    DefaultRouteContent(String name, String num) {
        this.name = name;
        this.num = num;
    }

}
