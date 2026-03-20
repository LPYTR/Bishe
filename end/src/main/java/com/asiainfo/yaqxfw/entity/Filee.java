package com.asiainfo.yaqxfw.entity;

import lombok.Data;

import java.util.Date;

//张恒写的
@Data
public class Filee {
    //1、期数
    private String id;

    //2、文件名
    private String fileName;

    //3、分类
    private Integer classification;

    //4、地区标识符号
    private String countySign;

    //5、时间
    private Date date;

    public Filee() {
    }

    public Filee(String id, String fileName, Integer classification, String countySign, Date date){
        this.id = id;
        this.fileName = fileName;
        this.classification = classification;
        this.countySign = countySign;
        this.date = date;
    }
    public Filee(String id,String fileName,Date date){
        this.id = id;
        this.fileName = fileName;;
        this.date = date;
    }
}
