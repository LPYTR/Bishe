package com.asiainfo.yaqxfw.config;


import com.asiainfo.yaqxfw.Exception.UserNotFoundException;
import com.asiainfo.yaqxfw.util.RsaUtils;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;

/**
 * @author LiLei
 * @date 2022/2/10 15:49
 * @description
 */

@Slf4j
public class MyDaoAuthenticationProvider extends DaoAuthenticationProvider {

    private static final String privateKey = "MIICdgIBADANBgkqhkiG9w0BAQEFAASCAmAwggJcAgEAAoGBAKWBkJqViZ8ag4OvsonqHo/1ugLyw53iihPxh6scdtqMXuboSjy2bu7KQ91rKd1ThBcOssqanF9VXHaOHPqe81DoeXZ4uhoxwR13810ifCnR/jEbf0nVIvRMV/1JuCZQecv1kNXDGGFtHqvSM7HGc+kJnlavgvi+KfkNmEUehbeFAgMBAAECgYA09RI6BGM2v5sZRdzQ+FKzKaNNUjR5joU0AHKys7bsE0JCjE1Ew/MXAS1Z6fJJWXHIlvFqlrI2Zu/hF3P6VWXxF2jZSuWVqFsiFrfaHsOteVkBcAGLmlKyuXbGXAHoq0QR0Xb9BrR6Nszfn+58EH+6xpSiDEzdxPnto9xNI/j2AQJBAN83bor7lB+N0HMX/uUZIsSOmf6YYPldpLOHw0oB8CLq9eKpFKGUI6DASI23ue2N//9wc/BjYMi3neXWNe44l8ECQQC90FFf5uaWbUh0fJ/crZ1xBbBxtelr8Uuju75ruWCfbKQNLqCpX1A9t9eZYHOZXuANCwlirIVbF+/NLQ/LtPDFAkEAscmt40cEMKm8mJ9JJ2KA3buTDkSCILwkXdZJhp3KjZVFaVYwl42tXvEoGLB4h6xtdSA1SAdvZA9T1WdrpyUuQQJACXuAtTPJzTYEap1XNyUNOno4SFX4JUZWqwVUC/mk1BIPWAE+UXfLgGnQwX7KB51vv/cPLvjDaLuXZT6dDWYqqQJAS/68D6jtgZKctfn3pTIIxffdAYlfh1OEE4qq/nhb3Ev1mrLSdAkMzr+s4a9QSX6GBNBv6wFUZybtZmlRAR7e3w==";

    public MyDaoAuthenticationProvider(UserDetailsService userDetailsService) {
        // 这个地方一定要对userDetailsService赋值，不然userDetailsService是null (这个坑有点深)
        setUserDetailsService(userDetailsService);
    }

    @SneakyThrows
    @Override
    protected void additionalAuthenticationChecks(UserDetails userDetails, UsernamePasswordAuthenticationToken authentication) throws AuthenticationException {
        String dtaPwsswd = userDetails.getPassword();
        String loginPwsswd = authentication.getCredentials().toString().trim();
        //对登陆密码进行解密
        String encryptPassword = loginPwsswd.replaceAll(" ", "+");
        String decryptPassword = RsaUtils.decryptByPrivateKey(privateKey, encryptPassword);
        if (!dtaPwsswd.equals(decryptPassword)) {
            logger.debug("身份验证失败: 密码与存储值不匹配");
            throw new UserNotFoundException("密码与存储值不匹配", 500);
        }
    }
}
