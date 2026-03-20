package com.asiainfo.yaqxfw.config;

import com.alibaba.fastjson.JSON;
import com.asiainfo.yaqxfw.annotation.Log;
import com.asiainfo.yaqxfw.entity.LogOperation;
import com.asiainfo.yaqxfw.mapper.YaqxfwLogMapper;
import com.asiainfo.yaqxfw.util.DateUtils;
import com.asiainfo.yaqxfw.util.StringUtils;
import com.asiainfo.yaqxfw.util.TokenProvider;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;

import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * @author kms
 * @date 2022-03-2022/3/9 14:14
 * @description
 */

@Aspect
@Component
@Slf4j
public class OperLogAspect {


    @Autowired
    private TokenProvider tokenProvider;

    @Autowired
    private YaqxfwLogMapper yaqxfwLogMapper;

    /**
     * 设置操作日志切入点 记录操作日志 在注解的位置切入代码
     */
    @Pointcut("@annotation(com.asiainfo.yaqxfw.annotation.Log)")
    public void operLogPoinCut() {
    }


    @Around("operLogPoinCut()")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        LogOperation yaqxfwLog = new LogOperation();

        log.info("方法进入时间：" + DateUtils.getTime());
        yaqxfwLog.setRequestTime(new Date());

        MethodSignature signature = (MethodSignature) point.getSignature();
        Method method = signature.getMethod();
        log.info("method=" + method.getName());
        yaqxfwLog.setMethod(method.getName());


        Log userAction = method.getAnnotation(Log.class);
        if (userAction != null) {
            log.info("操作模块:" + userAction.operModule());
            log.info("操作类型:" + userAction.operType());
            yaqxfwLog.setOpearteModule(userAction.operModule());
            yaqxfwLog.setOpearteType(userAction.operType());
        }

        // 获取RequestAttributes
        RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
        // 从获取RequestAttributes中获取HttpServletRequest的信息
        HttpServletRequest request = (HttpServletRequest) requestAttributes.resolveReference(RequestAttributes.REFERENCE_REQUEST);
        String url = request.getRequestURI();
        log.info("url=" + url);
        yaqxfwLog.setRequestUrl(url);


        String username = "";
        //请求的参数
        Map<String, String> requestMap = converMap(request.getParameterMap());
        log.info("url中的参数:" + requestMap);
        username = requestMap.get("username");
        //requestBody中的参数
        String requestBodyArgs = Arrays.toString(point.getArgs());
        log.info("requestBody中的参数:" + requestBodyArgs);
        /*
        if (requestBodyArgs.indexOf("tel") >= 0) {
            int beginIndex = requestBodyArgs.indexOf("username") + 3;
            int endIndex = requestBodyArgs.indexOf(",", beginIndex);
            tel = requestBodyArgs.substring(beginIndex, endIndex);
        }*/
        //最后从redis获取用户名
        if (StringUtils.isBlank(username)) {

            try {
                username = tokenProvider.getWebUser().getUsername();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        log.info("tel:" + username);
        yaqxfwLog.setLogTel(username);


        yaqxfwLog.setRequestDetail(requestBodyArgs + "\n" + JSON.toJSONString(requestMap));

        try {
            Object result = point.proceed();
            log.info("方法返回参数:" + result.toString());
            yaqxfwLog.setResponseDetail(result.toString());
            return result;
        } catch (Exception e) {
            e.printStackTrace();
            yaqxfwLog.setResponseDetail(e.getMessage());
            //  System.out.println(e.getMessage());
            throw new Exception(e.getMessage());
        } finally {
            log.info("方法结束时间：" + DateUtils.getTime());
            yaqxfwLog.setResponseTime(new Date());
            try {
                yaqxfwLogMapper.insert(yaqxfwLog);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }


    /**
     * 转换request 请求参数
     *
     * @param paramMap request获取的参数数组
     */
    public Map<String, String> converMap(Map<String, String[]> paramMap) {
        Map<String, String> rtnMap = new HashMap<String, String>();
        for (String key : paramMap.keySet()) {
            rtnMap.put(key, paramMap.get(key)[0]);
        }
        return rtnMap;
    }

}
