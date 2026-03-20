package com.asiainfo.yaqxfw.controller;


import com.asiainfo.yaqxfw.service.INormalTeletextService;
import com.asiainfo.yaqxfw.util.AjaxResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * <p>
 * 普通模式图文列表 前端控制器
 * </p>
 *
 * @author kms
 * @since 2022-08-23
 */
@RestController
@RequestMapping("/normalTeletext")
public class NormalTeletextController {

    @Autowired
    private INormalTeletextService iNormalTeletextService;

    /**
     * 获取图文列表信息
     *
     * @return
     */
    @GetMapping("/list")
    public AjaxResult getNormalTeletext(String type) {
        return iNormalTeletextService.getNormalTeletext(type);
    }

}

