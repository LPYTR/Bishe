package com.asiainfo.yaqxfw.entity;

import lombok.Data;
//张恒写的
@Data
public class County {
    //县市局标识号
    private Integer id;
    //县市局名称
    private String countyName;

    private String countySign;

    public County(int id, String countyName, String countySign) {
        this.id = id;
        this.countyName = countyName;
        this.countySign = countySign;
    }
}
