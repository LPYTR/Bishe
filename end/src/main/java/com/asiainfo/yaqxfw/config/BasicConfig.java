package com.asiainfo.yaqxfw.config;

import com.asiainfo.yaqxfw.entity.FtpEn;
import lombok.Data;
//张恒写的
@Data
public class BasicConfig {

    //区县pdf文件路径
    private String pdfLocation = "D:\\Intelligence-web\\pro_user\\zyfw\\webpage\\pprog\\pdf\\all";
    //市州pdf文件路径
    private String szLocation = "D:\\aaa\\fdlib";
    //pdf文件路径
    private String toPdfLocation = "D:\\aaa\\fclib3";
    //
    public FtpEn getSFtpEn(){
        FtpEn ftpEn = new FtpEn();
        //源FTP服务器IP地中
        ftpEn.setHost("10.201.149.67");
        //源FTP服务器端口号
        ftpEn.setPort(21);
        //源FTP服务器账号
        ftpEn.setUsername("admin");
        //源FTP服务器密码
        ftpEn.setPassword("yaanhp*");
        return ftpEn;
    }
}
