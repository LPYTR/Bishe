package com.asiainfo.yaqxfw.entity;

import lombok.Data;
//张恒写的
@Data
public class ClassOptions {
    private String value;

    private String label;

    public ClassOptions(String value,String label) {
        this.value = value;
        this.label = label;
    }
}
