package com.asiainfo.yaqxfw.entity.vo;
/**
 * @author 胡峻阁
 */
public class ResponseVO<T> {
    private String status; //
    private Integer code; // 状态码
    private String info; // 信息
    private T data; // 数据

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getInfo() {
        return info;
    }

    public void setInfo(String info) {
        this.info = info;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }
}
