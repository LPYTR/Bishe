package com.asiainfo.yaqxfw.mapper;

import com.asiainfo.yaqxfw.entity.WebUser;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.HashMap;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author LinPeng
 * @since 2022-08-12
 */
@Mapper
public interface WebUserMapper extends BaseMapper<WebUser> {

    String selectByUsername(@Param("username")String username);

    void updateByUsername(@Param("username") String username,@Param("loginErrTimes")String loginErrTimes);

    void updateLoginErrTimeByUsername(@Param("username") String username,@Param("loginErrTime")String loginErrTime);

    String selectPassByUsername(@Param("username")String username);

    /*根据username查找最近登录失败时间*/
    String selectLogErrTimeByUsername(@Param("username")String username);
}
