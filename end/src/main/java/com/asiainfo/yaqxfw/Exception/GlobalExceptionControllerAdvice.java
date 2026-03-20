package com.asiainfo.yaqxfw.Exception;


import com.asiainfo.yaqxfw.Exception.iot.MyRuntimeException;
import com.asiainfo.yaqxfw.util.AjaxResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.UndeclaredThrowableException;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionControllerAdvice {


    /**
     * 捕获用户登录失败
     */
    @ExceptionHandler(UndeclaredThrowableException.class)
    public AjaxResult handleLogin(HttpServletRequest request, UndeclaredThrowableException e) {
        System.out.println("进入第一个异常");
        String requestURI = request.getRequestURI();
        log.error("请求地址'{}',发生系统异常.", requestURI, e);
        return AjaxResult.error(e.getUndeclaredThrowable().getMessage());
    }


    /**
     * 系统异常
     */
    @ExceptionHandler(Exception.class)
    public AjaxResult handleException(HttpServletRequest request, Exception e) {
        System.out.println("进入第二个异常");
        System.out.println(e.toString());
        String requestURI = request.getRequestURI();
        log.error("请求地址'{}',发生系统异常.", requestURI, e);
        return AjaxResult.error("后台出现异常，请联系管理员");
    }

    @ExceptionHandler(MyRuntimeException.class)
    public AjaxResult handleMyRuntimeException(HttpServletRequest request, MyRuntimeException e) {
        System.out.println("进入第二个异常");
        System.out.println(e.toString());
        String requestURI = request.getRequestURI();
        log.error("请求地址'{}',发生系统异常.", requestURI, e);
        return AjaxResult.error(e.getCode(),e.getMessage());
    }
}
