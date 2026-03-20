package com.asiainfo.yaqxfw.controller;

/**
 * @author kms
 * @date 2022-09-2022/9/19 16:42
 * @description
 */

import org.apache.commons.httpclient.HttpClient;
import org.apache.commons.httpclient.HttpStatus;
import org.apache.commons.httpclient.MultiThreadedHttpConnectionManager;
import org.apache.commons.httpclient.methods.PostMethod;
import org.apache.commons.httpclient.params.HttpMethodParams;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import javax.servlet.http.HttpServletResponse;
import java.io.PrintWriter;

/**
 * 访问跳转
 */
@RestController
@RequestMapping("/forward")
public class RequestForwardController {

    @Autowired
    private RestTemplate restTemplate;


    @GetMapping("/forward")
    public void getList(@Param("url") String url, HttpServletResponse response) {
        PrintWriter pw = null;
        try {
            response.setContentType("text/html; charset=utf-8");
            String str = restTemplate.getForEntity(url, String.class).getBody();
            pw = response.getWriter();
            pw.write(str);
            pw.close();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (pw != null) {
                try {
                    pw.close();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }


    public static String postRequest(String targetUrl) {
        PostMethod post = null;
        String retrunString = "";
        HttpClient client = null;
        try {
            MultiThreadedHttpConnectionManager manager = new MultiThreadedHttpConnectionManager();
            //连接一个url的连接等待时间
            manager.getParams().setConnectionTimeout(8 * 1000);
            //连接上一个url，获取response的返回等待时间
            manager.getParams().setSoTimeout(10 * 1000);
            client = new HttpClient(manager);
            post = new PostMethod(targetUrl);
            post.getParams().setParameter(HttpMethodParams.HTTP_CONTENT_CHARSET, "UTF-8");
            //post.addRequestHeader("Content-Type", "text/html;charset=UTF-8");
            client.executeMethod(post);
            if (post.getStatusCode() == HttpStatus.SC_OK) {
                retrunString = new String(post.getResponseBodyAsString());
            } else {
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            post.releaseConnection();
            client.getHttpConnectionManager().closeIdleConnections(0);
        }
        return retrunString;
    }
}
