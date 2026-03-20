package com.asiainfo.yaqxfw.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.io.Serializable;
import java.util.Set;

/**
 * <p>
 * 
 * </p>
 *
 * @author LinPeng
 * @since 2022-08-12
 */
@TableName("web_user")
@ApiModel(value = "WebUser对象", description = "web_user实体类")
@Data
public class WebUser implements Serializable {


    private static final long serialVersionUID = 1L;

    @TableId
    private String username;

    private String password;

    private String city;

    private String county;

    private String town;

    private String type;

    private Boolean confirmNeed;
    // 用户权限，若不为1则报错
    private Integer isAdmin;

    private String defaultWeb;

    private String sgroup;

    /**
     * 用户唯一标识
     */
    @TableField(exist = false)
    private String token;

    /**
     * 登录时间
     */
    @TableField(exist = false)
    private Long loginTime;

    /**
     * 过期时间
     */
    @TableField(exist = false)
    private Long expireTime;

    /**
     * 权限列表
     */
    @TableField(exist = false)
    private Set<String> permissions;

}
