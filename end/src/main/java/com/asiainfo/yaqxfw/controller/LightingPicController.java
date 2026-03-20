package com.asiainfo.yaqxfw.controller;


import com.asiainfo.yaqxfw.entity.LightingPic;
import com.asiainfo.yaqxfw.service.ILightingPicService;
import com.asiainfo.yaqxfw.util.AjaxResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * <p>
 * 雷电图 前端控制器
 * </p>
 *
 * @author kms
 * @since 2022-09-08
 */
@RestController
@RequestMapping("/lightingPic")
public class LightingPicController {

    @Autowired
    private ILightingPicService iLightingPicService;

    /**
     * 查询雷电图片展示     *
     *
     * @return
     */
    @GetMapping("/getPics")
    public AjaxResult getPics() {
        List<LightingPic> lightingPics = iLightingPicService.listAll(true);
        return AjaxResult.success().put("data", lightingPics.get(0));
    }

}

