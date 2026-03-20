package com.asiainfo.yaqxfw.util;

import cn.hutool.core.lang.UUID;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.asiainfo.yaqxfw.Exception.iot.MyRuntimeException;
import com.asiainfo.yaqxfw.constants.Constants;
import com.asiainfo.yaqxfw.entity.WebUser;
import com.asiainfo.yaqxfw.entity.LoginUser;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * @author LiLei
 * @date 2022/1/26 11:25
 * @description
 */
@Slf4j
@Component
public class TokenProvider {

    // 令牌自定义标识
    @Value("${token.header}")
    private String header;

    // 令牌秘钥
    @Value("${token.secret}")
    private String secret;

    // 令牌有效期（默认30分钟）
    @Value("${token.expireTime}")
    private int expireTime;

    protected static final long MILLIS_SECOND = 1000;

    protected static final long MILLIS_MINUTE = 60 * MILLIS_SECOND;

    private static final Long MILLIS_MINUTE_TEN = 20 * 60 * 1000L;

    @Autowired
    private RedisUtil redisUtil;

    /**
     * 获取用户身份信息
     *
     * @return 用户信息
     */
    public LoginUser getLoginUser(HttpServletRequest request) {
        // 获取请求携带的令牌
        String token = getToken(request);
        return getLoginUser2(token);
    }

    public LoginUser getLoginUser2(String token) {
        // 获取请求携带的令牌
        if (StringUtils.isNotEmpty(token)) {
            try {
                Claims claims = parseToken(token);
                // 解析对应的权限以及用户信息
                String uuid = (String) claims.get(Constants.LOGIN_USER_KEY);
                String userKey = getTokenKey(uuid);
                Object map = redisUtil.getCacheObject(userKey);
                LoginUser user = JSON.parseObject(JSON.toJSONString(map), new TypeReference<LoginUser>() {
                });
                return user;
            } catch (Exception e) {
                log.error("获取用户身份信息失败", e);
            }
        }
        return null;
    }


    /**
     * 设置用户身份信息
     */
    public void setLoginUser(LoginUser loginUser) {
        if (loginUser != null && StringUtils.isNotEmpty(loginUser.getToken())) {
            refreshToken(loginUser);
        }
    }

    /**
     * 删除用户身份信息
     */
    public void delLoginUser(String token) {
        if (StringUtils.isNotEmpty(token)) {
            String userKey = getTokenKey(token);
            redisUtil.deleteObject(userKey);
        }
    }

    /**
     * 创建令牌
     *
     * @param loginUser 用户信息
     * @return 令牌
     */
    public String createToken(LoginUser loginUser) {
        String token = UUID.fastUUID().toString();
        loginUser.setToken(token);
        refreshToken(loginUser);
        Map<String, Object> claims = new HashMap<>();
        claims.put(Constants.LOGIN_USER_KEY, token);
        return createToken(claims);
    }

    /**
     * 验证令牌有效期，相差不足20分钟，自动刷新缓存
     *
     * @param loginUser
     * @return 令牌
     */
    public void verifyToken(LoginUser loginUser) {
        long expireTime = loginUser.getExpireTime();
        long currentTime = System.currentTimeMillis();
        if (expireTime - currentTime <= MILLIS_MINUTE_TEN) {
            refreshToken(loginUser);
        }
    }

    /**
     * 刷新令牌有效期
     *
     * @param loginUser 登录信息
     */
    public void refreshToken(LoginUser loginUser) {
        loginUser.setLoginTime(System.currentTimeMillis());
        loginUser.setExpireTime(loginUser.getLoginTime() + expireTime * MILLIS_MINUTE);
        // 根据uuid将loginUser缓存
        String userKey = getTokenKey(loginUser.getToken());
        redisUtil.setCacheObject(userKey, loginUser, expireTime, TimeUnit.MINUTES);
    }

    /**
     * 从数据声明生成令牌
     *
     * @param claims 数据声明
     * @return 令牌
     */
    private String createToken(Map<String, Object> claims) {
        String token = Jwts.builder()
                .setClaims(claims)
                .signWith(SignatureAlgorithm.HS512, secret).compact();
        return token;
    }

    /**
     * 从令牌中获取数据声明
     *
     * @param token 令牌
     * @return 数据声明
     */
    private Claims parseToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(secret)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * 从令牌中获取用户名
     *
     * @param token 令牌
     * @return 用户名
     */
    public String getUsernameFromToken(String token) {
        Claims claims = parseToken(token);
        return claims.getSubject();
    }

    public LoginUser getLoginUser() {
        // 获取RequestAttributes
        RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
        // 从获取RequestAttributes中获取HttpServletRequest的信息
        HttpServletRequest request = (HttpServletRequest) requestAttributes.resolveReference(RequestAttributes.REFERENCE_REQUEST);
        return getLoginUser(request);
    }



    /**
     * 获取请求token
     *
     * @param request
     * @return token
     */
    private String getToken(HttpServletRequest request) {
        String token = request.getHeader(header);
        if (StringUtils.isNotEmpty(token) && token.startsWith(Constants.TOKEN_PREFIX)) {
            token = token.replace(Constants.TOKEN_PREFIX, "");
        }
        return token;
    }

    private String getTokenKey(String uuid) {
        return Constants.LOGIN_TOKEN_KEY + uuid;
    }

    /**
     * 注销用户信息，删除缓存中的token
     * @return
     */
    public AjaxResult logoutUser(){
        // 从缓存中获取用户的token
        String userToken = getLoginUser().getToken();
        if(StringUtils.isNotEmpty(userToken)){
            // 删除用户的token
            delLoginUser(userToken);
            return AjaxResult.success();
        }
        return AjaxResult.error("删除用户成功");
    }


    /**
     * 获取WebUser用户信息
     * @return
     */
    public WebUser getWebUser(){
        return getLoginUser().getWebUser();
    }
    /**
     * 判断是否可以查询其他区县的信息 county为雅安的可以任意访问，其他的只能访问对应登录信息的
     * @author Shi
     * @version 1.0
     * @date 2024/7/7 15:33
     */
    public Map<String, String> queryRoleByCountyAndTown(String county,String town) {
        HashMap<String, String> map = new HashMap<>();
        //从security中获取用户
        Authentication authentication = SecurityUtils.getAuthentication();
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
//        WebUser user = webUserMapper.selectOne(new LambdaQueryWrapper<WebUser>().eq(WebUser::getUsername, "yaqxj"));
        WebUser user = loginUser.getWebUser();
        if (user == null) {
            throw new MyRuntimeException("请登录！",500);
        }
        boolean isCountyEmpty = StringUtils.isEmpty(county);
        boolean isTownEmpty = StringUtils.isEmpty(town);
        String userCounty = user.getCounty();
        if(userCounty.equals("雅安") || userCounty.equals("达州")) {
            //当前用户是市级用户传参为空表示查询所有区县，不为空查询指定的区县
            county =  isCountyEmpty ? null : county;
            town = isTownEmpty ? null : town;
            map.put("county",county);
            map.put("town",town);
            return map;
        }
        //区县级用户判断county是否是自己所在区县
        if(isCountyEmpty){
            map.put("county", userCounty);
        }else if(userCounty.equals(county)) {
            //为空查询所有
            map.put("county",county);
        }else{
            throw new MyRuntimeException("无权限查询其他区县！",401);
        }
        if (isTownEmpty){
            map.put("town",user.getTown());
        }else if(user.getTown().equals(town)) {
            //为空查询所有
            map.put("town",town);
        }else{
            throw new MyRuntimeException("无权限查询其他区县！",401);
        }
        return map;
    }



}
