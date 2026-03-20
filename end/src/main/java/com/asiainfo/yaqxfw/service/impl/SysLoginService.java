package com.asiainfo.yaqxfw.service.impl;

import com.asiainfo.yaqxfw.constants.Constants;
import com.asiainfo.yaqxfw.entity.LoginUser;
import com.asiainfo.yaqxfw.entity.WebUser;
import com.asiainfo.yaqxfw.mapper.WebUserMapper;
import com.asiainfo.yaqxfw.util.AjaxResult;
import com.asiainfo.yaqxfw.util.RsaUtils;
import com.asiainfo.yaqxfw.util.StringUtils;
import com.asiainfo.yaqxfw.util.TokenProvider;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

/**
 * @author LiLei
 * @date 2022/2/11 9:56
 * @description
 */
@Component
@Slf4j
public class SysLoginService {

    @Autowired
    private TokenProvider tokenProvider;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private WebUserMapper webUserMapper;

    // 密码最小长度
    private static final int PASSWORD_MIN_LENGTH = 12;

    // 弱强度密码等级
    private static final int PASSWORD_WEAK_LEVEL = 1;

    // 中强度密码等级
    private static final int PASSWORD_MIDDLE_LEVEL = 2;

    // 高强度密码等级
    private static final int PASSWORD_STRONG_LEVEL = 3;

    // 非法密码等级
    private static final int PASSWORD_ILLEGAL_LEVEL = 0;


    // 弱强度密码
    private static final int PASSWORD_WEAK = 15;

    // 中强度密码
    private static final int PASSWORD_MIDDLE = 18;

    // 高强度密码
    private static final int PASSWORD_HEIGHT = 21;


    /**
     * 用户登录模块
     *
     * @param username
     * @param password
     * @return
     */
    public AjaxResult login(String username, String password, Boolean type) {
        if (StringUtils.isBlank(username)) {
            return AjaxResult.error("用户名为空");
        } else {
            username = username+type;
        }
        if (StringUtils.isBlank(password)) {
            return AjaxResult.error("密码为空");
        }
        // 用户验证 跳转UserDetailsServiceImpl
        Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(username, password));
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        String trim = loginUser.getWebUser().getCounty().trim();
        if (trim.indexOf("区") > 0) {
            trim = trim.substring(0, trim.indexOf("区"));
        } else if (trim.indexOf("县") > 0) {
            trim = trim.substring(0, trim.indexOf("县"));
        }
        // 生成token
        return AjaxResult.success().put("token", tokenProvider.createToken(loginUser))
                .put("county", trim)
                .put("name", loginUser.getWebUser().getUsername().trim())
                .put("type", loginUser.getWebUser().getType().trim())
                .put("isAdmin", loginUser.getWebUser().getIsAdmin())
                .put("confirmNeed", loginUser.getWebUser().getConfirmNeed());
    }

    /**
     * 用户注销时，调用注销方法删除redis缓存中的用户信息
     *
     * @return
     */
    public AjaxResult logout() {
        return tokenProvider.logoutUser();
    }


    /**
     * 修改用户密码
     *
     * @param newPassword
     * @return
     */
    public AjaxResult updatePassword(String oldPassword, String newPassword) throws Exception {

        String privateKey = "MIICdgIBADANBgkqhkiG9w0BAQEFAASCAmAwggJcAgEAAoGBAKWBkJqViZ8ag4OvsonqHo/1ugLyw53iihPxh6scdtqMXuboSjy2bu7KQ91rKd1ThBcOssqanF9VXHaOHPqe81DoeXZ4uhoxwR13810ifCnR/jEbf0nVIvRMV/1JuCZQecv1kNXDGGFtHqvSM7HGc+kJnlavgvi+KfkNmEUehbeFAgMBAAECgYA09RI6BGM2v5sZRdzQ+FKzKaNNUjR5joU0AHKys7bsE0JCjE1Ew/MXAS1Z6fJJWXHIlvFqlrI2Zu/hF3P6VWXxF2jZSuWVqFsiFrfaHsOteVkBcAGLmlKyuXbGXAHoq0QR0Xb9BrR6Nszfn+58EH+6xpSiDEzdxPnto9xNI/j2AQJBAN83bor7lB+N0HMX/uUZIsSOmf6YYPldpLOHw0oB8CLq9eKpFKGUI6DASI23ue2N//9wc/BjYMi3neXWNe44l8ECQQC90FFf5uaWbUh0fJ/crZ1xBbBxtelr8Uuju75ruWCfbKQNLqCpX1A9t9eZYHOZXuANCwlirIVbF+/NLQ/LtPDFAkEAscmt40cEMKm8mJ9JJ2KA3buTDkSCILwkXdZJhp3KjZVFaVYwl42tXvEoGLB4h6xtdSA1SAdvZA9T1WdrpyUuQQJACXuAtTPJzTYEap1XNyUNOno4SFX4JUZWqwVUC/mk1BIPWAE+UXfLgGnQwX7KB51vv/cPLvjDaLuXZT6dDWYqqQJAS/68D6jtgZKctfn3pTIIxffdAYlfh1OEE4qq/nhb3Ev1mrLSdAkMzr+s4a9QSX6GBNBv6wFUZybtZmlRAR7e3w==";

        String realPassword = RsaUtils.decryptByPrivateKey(privateKey, newPassword);

        // 获取当前用户
        LoginUser loginUser = tokenProvider.getLoginUser();
        String passwordCurrent = loginUser.getPassword();
        System.out.println("passwordCurrent=" + passwordCurrent);
        // 如果旧密码和以前的密码相同则提示不可修改
        if (passwordCurrent.equals(realPassword)) {
            return AjaxResult.error("新密码和旧密码一致，不可进行修改");
        }


        //密码长度大于8位且至少包含字母、数字、特殊符号
        if (!realPassword.matches("^\\d+$") && !realPassword.matches("^[a-zA-z]")
                && !realPassword.matches("^[!@#$%^&*]") && realPassword.length() < 8){
            return AjaxResult.error("密码长度大于8位且至少包含字母、数字、特殊符号");
        }

        // 为对象设置新密码,并传入修改数据库
        WebUser webUser = loginUser.getWebUser();
        webUser.setPassword(realPassword);
        // 修改成功，则清除redis缓存
        if (webUserMapper.updateById(webUser) == Constants.OPERATION_FAIL) {
            return AjaxResult.error("密码修改失败，请检查后台");
        }
        // 修改密码成功返回操作成功
        return AjaxResult.success();

    }

}
