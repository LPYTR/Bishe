package com.asiainfo.yaqxfw.service.impl;

import com.asiainfo.yaqxfw.entity.LoginUser;
import com.asiainfo.yaqxfw.entity.WebUser;
import com.asiainfo.yaqxfw.service.ITelephoneService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 *
 * @author LinPeng
 * @date 2022/8/12
 */
@Slf4j
@Service("userDetailsService")
public class UserDetailsServiceImpl implements UserDetailsService {


    @Autowired
    private ITelephoneService iTelephoneService;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 在这里对username字符串进行截取，后四个字符和前面的字符
        String type = username.substring(username.length()-4,username.length());
        if (type.equals("alse")) {
            type = username.substring(username.length()-5,username.length());
            username = username.substring(0,username.length()-5);
        } else {
            username = username.substring(0,username.length()-4);
        }
        // 通过username从web_user表中获取数据
        WebUser webUserByUsername = iTelephoneService.getWebUserByUsername(username);
        // 判断获取结果
        if(webUserByUsername==null){
            log.error("用户登录失败:匹配不到该手机号");
            // 抛出用户名无法找到异常
            throw new RuntimeException("用户登录失败：匹配不到用户名");
        }
        // 如果type为true则需要进一步判断isAdmin，如果为false则直接跳过
        if (type.equals("true") && webUserByUsername.getIsAdmin()!=1){
            log.error("用户登录失败:用户权限不足!");
            throw new RuntimeException("用户登录失败：用户权限不足！");
        }
        // 成功则返回一个登录的对象
        return new LoginUser(webUserByUsername,null);
    }
}
