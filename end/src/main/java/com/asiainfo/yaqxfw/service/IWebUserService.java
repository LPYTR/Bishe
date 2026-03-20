package com.asiainfo.yaqxfw.service;

import com.asiainfo.yaqxfw.entity.Telephone;
import com.asiainfo.yaqxfw.entity.WebUser;
import com.asiainfo.yaqxfw.util.AjaxResult;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author LinPeng
 * @since 2022-08-12
 */
public interface IWebUserService extends IService<WebUser> {
    /**
     * 运营端登录
     * @param username
     * @param password
     * @return
     * @throws Exception
     */
    AjaxResult login(String username,String password, Boolean type) throws Exception;
    AjaxResult logout();
    AjaxResult modifyPassword(String oldPassword,String newPassword) throws Exception;
}
