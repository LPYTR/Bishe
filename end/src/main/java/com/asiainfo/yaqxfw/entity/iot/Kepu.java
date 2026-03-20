package com.asiainfo.yaqxfw.entity.iot;


import lombok.Data;

import java.util.Date;

@Data
public class Kepu {
    private int id;
    private String title;
    private String writer;
    private int count;
    private Date createTime;
    private String content;
}
