package com.asiainfo.yaqxfw.Exception.iot;

/**
 * @author Shi
 * @version 1.0
 * @description: 自定义异常
 * @date 2024/7/7 18:07
 */
public class MyRuntimeException extends RuntimeException {
    private Integer code;
    public MyRuntimeException(String message, Integer code){
        super(message);
        this.code=code;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }
}

