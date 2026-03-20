package com.asiainfo.yaqxfw.controller;


import com.asiainfo.yaqxfw.annotation.Log;
import com.asiainfo.yaqxfw.service.IWebUserService;
import com.asiainfo.yaqxfw.util.AjaxResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


/**
 *登录模块
 * @author LinPeng、HJG
 * @since 2022-08-12
 */
@RestController
@RequestMapping("/webUser")
@Slf4j
public class WebUserController{

    @Autowired
    private IWebUserService iWebUserService;

    /**
     * 运营端登录模块
     *
     * @param username
     * @param password
     * @return
     */
    @GetMapping("/login")
    @Log(operModule = "登录模块", operType = "运营端登录")
    public AjaxResult login(@RequestParam("username") String username,
                            @RequestParam("password") String password) throws Exception{
        return iWebUserService.login(username, password, true);
    }

    /**
     *
     * @param username
     * @param password
     * @return
     * @throws Exception
     */
    @GetMapping("/user")
    @Log(operModule = "登录模块", operType = "平台端登录")
    public AjaxResult userLogin(@RequestParam("username") String username,
                            @RequestParam("password") String password) throws Exception{
        return iWebUserService.login(username, password, false);
    }

    /**
     * 用户注销，清空redis缓存
     *
     * @return
     */
    @GetMapping("/logout")
    @Log(operModule = "注销模块", operType = "运营端退出注销")
    public AjaxResult logout() {
        return iWebUserService.logout();
    }

    /**
     * 修改密码
     * @param newPassword
     * @return
     */
    @PostMapping("/modifyPassword")
    @Log(operModule = "登录模块", operType = "修改密码")
    public AjaxResult modifyPassword(@RequestParam("oldPassword") String oldPassword,
                                     @RequestParam("newPassword") String newPassword) throws Exception {
        System.out.println("oldPassword=" + oldPassword);
        System.out.println("newPassword=" + newPassword);
        log.info("修改密码");
        return iWebUserService.modifyPassword(oldPassword, newPassword);

    }
}

