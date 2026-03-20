package com.asiainfo.yaqxfw.enums;

import com.asiainfo.yaqxfw.util.StringUtils;
import lombok.extern.slf4j.Slf4j;

/**
 * @author kms
 * @date 2022-09-2022/9/7 10:46
 * @description
 */

@Slf4j
public enum DefaultStation {

    YCQ("雨城", "十里原湾"),
    TQX("天全", "天全"),
    BXX("宝兴", "宝兴"),
    LSX("芦山", "芦山"),
    MSX("名山", "名山"),
    RJX("荥经", "荥经"),
    HYX("汉源", "汉源"),
    SMX("石棉", "石棉");

    private String district;
    private String sName;

    public String getDistrict() {
        return district;
    }

    public String getsName() {
        return sName;
    }

    private DefaultStation(String district, String sName) {
        this.district = district;
        this.sName = sName;
    }

    public static DefaultStation getSuitableDistrict(String county) {
        for (DefaultStation station : DefaultStation.values()) {
            if (StringUtils.isNotBlank(county) && county.contains(station.getDistrict())) {
                return station;
            }
        }
        return YCQ;
    }
}
