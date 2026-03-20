package com.asiainfo.yaqxfw.entity;

import lombok.Data;
//张恒写的
@Data
public class Classification {
    //分类标识
    private Integer id;
    //分类名称
    private String classificationName;
    //分类标识（字母）
    private String classificationSign;

    public Classification(int id, String classificationName, String classificationSign) {
        this.id = id;
        this.classificationName = classificationName;
        this.classificationSign = classificationSign;
    }
}
