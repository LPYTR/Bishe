package com.asiainfo.yaqxfw.Exception;


public class UserNotFoundException extends RuntimeException {
    private Integer code;
    public UserNotFoundException(String message, Integer code){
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
