package com.asiainfo.yaqxfw.service.impl;

import com.asiainfo.yaqxfw.entity.WebUser;
import com.asiainfo.yaqxfw.mapper.WebUserMapper;
import com.asiainfo.yaqxfw.service.IWebUserService;
import com.asiainfo.yaqxfw.util.AjaxResult;

import com.asiainfo.yaqxfw.util.RsaUtils;
import com.asiainfo.yaqxfw.util.StringUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Base64;
import java.util.Date;
import java.util.concurrent.TimeUnit;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author LinPeng
 * @since 2022-08-12
 */
@Service
@Slf4j
public class WebUserServiceImpl extends ServiceImpl<WebUserMapper, WebUser> implements IWebUserService {


    private static final String privateKey = "MIICdgIBADANBgkqhkiG9w0BAQEFAASCAmAwggJcAgEAAoGBAKWBkJqViZ8ag4OvsonqHo/1ugLyw53iihPxh6scdtqMXuboSjy2bu7KQ91rKd1ThBcOssqanF9VXHaOHPqe81DoeXZ4uhoxwR13810ifCnR/jEbf0nVIvRMV/1JuCZQecv1kNXDGGFtHqvSM7HGc+kJnlavgvi+KfkNmEUehbeFAgMBAAECgYA09RI6BGM2v5sZRdzQ+FKzKaNNUjR5joU0AHKys7bsE0JCjE1Ew/MXAS1Z6fJJWXHIlvFqlrI2Zu/hF3P6VWXxF2jZSuWVqFsiFrfaHsOteVkBcAGLmlKyuXbGXAHoq0QR0Xb9BrR6Nszfn+58EH+6xpSiDEzdxPnto9xNI/j2AQJBAN83bor7lB+N0HMX/uUZIsSOmf6YYPldpLOHw0oB8CLq9eKpFKGUI6DASI23ue2N//9wc/BjYMi3neXWNe44l8ECQQC90FFf5uaWbUh0fJ/crZ1xBbBxtelr8Uuju75ruWCfbKQNLqCpX1A9t9eZYHOZXuANCwlirIVbF+/NLQ/LtPDFAkEAscmt40cEMKm8mJ9JJ2KA3buTDkSCILwkXdZJhp3KjZVFaVYwl42tXvEoGLB4h6xtdSA1SAdvZA9T1WdrpyUuQQJACXuAtTPJzTYEap1XNyUNOno4SFX4JUZWqwVUC/mk1BIPWAE+UXfLgGnQwX7KB51vv/cPLvjDaLuXZT6dDWYqqQJAS/68D6jtgZKctfn3pTIIxffdAYlfh1OEE4qq/nhb3Ev1mrLSdAkMzr+s4a9QSX6GBNBv6wFUZybtZmlRAR7e3w==";
    @Autowired
    private SysLoginService sysLoginService;

    @Autowired
    private WebUserMapper webUserMapper;

    /**
     * 平台端登录
     *
     * @param username
     * @param password
     * @return
     */
    @Override
    public AjaxResult login(String username, String password, Boolean type) throws Exception {
        /**
         * 1.读取错误次数，判断loginErrTimes是否为5
         *  如果是5，判断时间是否超过10分钟，如果是将loginErrTimes设置为0，如果不是直接退出
         **/
        String pass = webUserMapper.selectPassByUsername(username); //获取真实密码
        String encryptPassword = password.replaceAll(" ", "+");
        String decryptPassword = RsaUtils.decryptByPrivateKey(privateKey, encryptPassword); //获取输入密码
        System.out.println("decryptPassword:" + decryptPassword);
        if(StringUtils.isBlank(username)) {
            return AjaxResult.error("用户名为空！", 500);
        }else if(StringUtils.isBlank(decryptPassword)){
            return AjaxResult.error("密码为空！", 500);
        }else{
            String loginErrTimes = webUserMapper.selectByUsername(username);
            if(loginErrTimes == null){
                loginErrTimes = "0";
            }
            System.out.println("lets:" + loginErrTimes);
            int i = Integer.parseInt(loginErrTimes);
            if (i == 5) {
                if ((webUserMapper.selectLogErrTimeByUsername(username)) != null && (webUserMapper.selectLogErrTimeByUsername(username)) != "") {
                    //如果时间有的话，就对比是否超过10分钟.
                    String startDate = webUserMapper.selectLogErrTimeByUsername(username); //获取第一次错误的时间秒数
                    Date endDate = new Date(); //获取当前的秒数
                    System.out.println("当前秒数：" + endDate.getTime());
                    long diffInMilliSeconds = Math.abs(endDate.getTime() - Long.parseLong(startDate)); //取差值
                    long diffInMinutes = TimeUnit.MINUTES.convert(diffInMilliSeconds, TimeUnit.MILLISECONDS); //计算有多少分钟
                    if (diffInMinutes < 10) {
                        return AjaxResult.error("您已连续五次密码输入错误，账户已被锁定，请10分钟后再试！", 500);
                    } else if (diffInMinutes >= 10) {
                        webUserMapper.updateByUsername(username, "0");
                    }
                } else {
                    webUserMapper.updateLoginErrTimeByUsername(username, "0");
                }
            } else {
                /**
                 * 如果错误登录次数没有5次，判断密码是否正确
                 */
                //如果密码错误
                if (pass.equals(decryptPassword)) {
                    webUserMapper.updateByUsername(username, "0");
                    webUserMapper.updateLoginErrTimeByUsername(username, "0");
                    return sysLoginService.login(username, password, type);
                } else {
                    //查询错误次数
                    if ((webUserMapper.selectByUsername(username)) != null && (webUserMapper.selectByUsername(username)) != "") {
                        String s = webUserMapper.selectByUsername(username);
                        int s2 = Integer.parseInt(s) + 1;
                        if (s2 == 1) {
                            String endTime = "" + new Date().getTime();
                            webUserMapper.updateLoginErrTimeByUsername(username, endTime);
                        }
                        String s4 = "" + s2;
                        String s3 = "密码错误，且已经错误输入" + s2 + "次，请重试。连续五次密码错误账户将被锁定。";
                        webUserMapper.updateByUsername(username, s4);
                        return AjaxResult.error(s3, 500);
                    } else {
                        webUserMapper.updateByUsername(username, "1");
                        String endTime = "" + new Date().getTime();
                        webUserMapper.updateLoginErrTimeByUsername(username, endTime);
                        return AjaxResult.error("密码错误，且已经错误输入1次，请重试。连续五次密码错误账户将被锁定。", 500);
                    }
                }
            }
        }
        /**
         *
        **/
        webUserMapper.updateByUsername(username,"0");
        webUserMapper.updateLoginErrTimeByUsername(username,"0");
        return sysLoginService.login(username, password, type);
    }
    /**
     * 用户注销
     *
     * @return
     */
    @Override
    public AjaxResult logout() {
        return sysLoginService.logout();
    }

    /**
     * 修改密码
     *
     * @param oldPassword
     * @param newPassword
     * @return
     * @throws Exception
     */
    @Override
    public AjaxResult modifyPassword(String oldPassword, String newPassword) throws Exception {
        return sysLoginService.updatePassword(oldPassword, newPassword);
    }

}
