package com.asiainfo.yaqxfw.controller;

import com.alibaba.fastjson.JSONObject;
import com.asiainfo.yaqxfw.entity.LoginUser;
import com.asiainfo.yaqxfw.entity.Telephone;
import com.asiainfo.yaqxfw.entity.WebUser;
import com.asiainfo.yaqxfw.service.ITelephoneService;
import com.asiainfo.yaqxfw.util.AjaxResult;
import com.asiainfo.yaqxfw.util.TokenProvider;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.*;

/**
 * @author wangxy
 * @date 2022年07月01日 9:22
 */
@RestController
@RequestMapping("/apiWeChatInfo")
@Slf4j
public class SysWeChatController {

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private ITelephoneService iTelephoneService;


    @Autowired
    private TokenProvider tokenProvider;

    //需注意保密
    //private static final String appid = "wxea9a0a9d0b939632";
    private static final String appid = "wx0628bf111c7d1c07";
    //private static final String secret = "ba3096f1dda54874b743003ea491e2e0";
    private static final String secret = "611dd794c0d4311432e143771ab97e27";

    /**
     * 微信登陆
     *
     * @return 用户信息
     */
    @GetMapping("/login")
    //@Log(operModule = "登陆模块", operType = "手机登陆")
    public AjaxResult login(String getNumberCode) throws Exception {
        if (StringUtils.isBlank(getNumberCode)) {
            return AjaxResult.error("请求参数为空");
        }


        String tel = "";
        try {
            //tel = getNumberCode;
            //获取access_token，后面获取电话号码要使用
            String accessTokenUrl = "https://api.weixin.qq.com/cgi-bin/token?grant_type=client_credential&appid=" + appid + "&secret=" + secret;
            String returnStr1 = restTemplate.getForEntity(accessTokenUrl, String.class).getBody();
            log.info("returnStr1=" + returnStr1);
            JSONObject jsonObject2 = JSONObject.parseObject(returnStr1);
            String accessToken = jsonObject2.getString("access_token");
            log.info("accessToken=" + accessToken);

            //获取用户电话号码
            String getNumberUrl = "https://api.weixin.qq.com/wxa/business/getuserphonenumber?access_token=" + accessToken;
            Map<String, String> param = new HashMap<String, String>();
            param.put("code", getNumberCode);
            String returnStr2 = restTemplate.postForEntity(getNumberUrl, param, String.class).getBody();
            log.info("returnStr2=" + returnStr2);
            JSONObject jsonObject3 = JSONObject.parseObject(returnStr2);
            tel = jsonObject3.getJSONObject("phone_info").getString("phoneNumber");
            log.info("tel=" + tel);
        } catch (RestClientException e) {
            e.printStackTrace();
            return AjaxResult.error("获取电话号码出错");
        }
        if (StringUtils.isBlank(tel)) {
            return AjaxResult.error("获取电话为空");
        }

        //通过电话号码获取用户信息
        LoginUser loginUser = new LoginUser();
        loginUser.setUserId(tel);
        WebUser webUser = new WebUser();
        webUser.setUsername(tel);
        webUser.setPassword(tel);
        loginUser.setWebUser(webUser);

        List<Telephone> phones = iTelephoneService.getPhones(tel);
        Set<String> permissions = new HashSet<String>();
        if (phones != null && phones.size() > 0) {
            loginUser.setWhetherProfessionalUser(true);
            //用户存在，设置用户权限
            for (Telephone telephone : phones) {
                permissions.add(telephone.getType());
                loginUser.setCity(telephone.getCity());
                loginUser.setCounty(telephone.getCounty());
                loginUser.setTown(telephone.getTown());
                loginUser.setDuty(telephone.getDuty());
                if (telephone.isCityUser()) {
                    loginUser.setWhetherCityUser(true);
                } else if (telephone.isCountyUser()) {
                    loginUser.setWhetherCountyUser(true);
                } else {
                    loginUser.setWhetherTownUser(true);
                }
            }
            loginUser.setPermissions(permissions);
        } else {
            loginUser.setWhetherProfessionalUser(false);
        }

        AjaxResult ajaxResult = AjaxResult.success();
        ajaxResult.put("token", tokenProvider.createToken(loginUser));
        ajaxResult.put("loginUser", loginUser);
        log.info("ajaxResult=" + ajaxResult);
        return ajaxResult;
    }
}
