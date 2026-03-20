package com.asiainfo.yaqxfw.entity;

import java.io.Serializable;

public class CalloutUser implements Serializable {

    private static final long serialVersionUID = -713803025550645598L;

    private String tel;

    private String name;

    private String remark;

    public CalloutUser() {
        this.remark = "";
    }

    public CalloutUser(String tel, String name) {
        this.tel = tel;
        this.name = name;
        this.remark = "";
    }

    public CalloutUser(String tel, String name, String remark) {
        this.tel = tel;
        this.name = name;
        this.remark = remark;
    }

    public String getTel() {
        return tel;
    }

    public void setTel(String tel) {
        this.tel = tel;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
