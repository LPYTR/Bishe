package com.asiainfo.yaqxfw.entity;

import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Set;

/**
 * @author LiLei
 * @date 2022/1/27 12:48
 * @description
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class LoginUser implements UserDetails {

    /**
     * 用户ID
     */
    private String userId;

    /**
     * 用户唯一标识
     */
    private String token;

    /**
     * 登录时间
     */
    private Long loginTime;

    /**
     * 过期时间
     */
    private Long expireTime;


    /**
     * 是否为市专业用户
     */
    private boolean whetherProfessionalUser;


    /**
     * 权限列表
     */
    private Set<String> permissions;


    /**
     * 归属市
     */
    private String city;


    /**
     * 归属县
     */
    private String county;


    /**
     * 归属镇
     */
    private String town;

    /**
     * 归属镇
     */
    private String duty;


    public boolean adminRole() {
        return "管理员".equals(duty.trim());
    }

    /**
     * 是否为市一级用户
     */
    private boolean whetherCityUser;

    /**
     * 是否为市一级用户
     */
    private boolean whetherCountyUser;


    /**
     * 是否为市一级用户
     */
    private boolean whetherTownUser;


    /**
     * web_user中的数据
     */
    private WebUser webUser;

    public LoginUser(WebUser webUser, Set<String> permissions) {
        this.webUser = webUser;
        this.permissions = permissions;
    }

    /**
     * UserDetails接口需要重写的方法当前没有使用该权限
     *
     * @return
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return null;
    }

    /**
     * 获取登录用户的密码
     *
     * @return
     */
    @Override
    public String getPassword() {
        return webUser.getPassword();
    }

    /**
     * 获取当前登录的用户名
     *
     * @return
     */
    @Override
    public String getUsername() {
        return webUser.getUsername();
    }


    /**
     * 账户是否未过期,过期无法验证
     */
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    /**
     * 指定用户是否解锁,锁定的用户无法进行身份验证
     *
     * @return
     */
    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    /**
     * 指示是否已过期的用户的凭据(密码),过期的凭据防止认证
     *
     * @return
     */
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    /**
     * 是否可用 ,禁用的用户不能身份验证
     *
     * @return
     */
    @Override
    public boolean isEnabled() {
        return true;
    }


}
