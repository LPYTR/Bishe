package com.asiainfo.yaqxfw.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FtpEn implements Serializable{
    /*主键id*/
    private String id;

    /*ftp地址*/
    private String host;

    /*端口号*/
    private Integer port;

    /*账户名*/
    private String username;

    /*密码*/
    private String password;

    /*保留*/
    private String reserve;
}
