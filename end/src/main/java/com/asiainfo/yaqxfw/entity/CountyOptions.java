package com.asiainfo.yaqxfw.entity;

import lombok.Data;

import java.util.List;
//张恒写的
@Data
public class CountyOptions {

    private String value;

    private String label;

    private List<ClassOptions> children;

    public CountyOptions(String value, String label, List<ClassOptions> children) {
        this.value = value;
        this.label = label;
        this.children = children;
    }
}
