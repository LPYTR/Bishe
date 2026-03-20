package com.asiainfo.yaqxfw.controller;


import com.asiainfo.yaqxfw.entity.RainLivePic;
import com.asiainfo.yaqxfw.service.IRainLivePicService;
import com.asiainfo.yaqxfw.util.AjaxResult;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * <p>
 * 专业专项的栏目 前端控制器
 * </p>
 *
 * @author kms
 * @since 2022-08-25
 */
@RestController
@RequestMapping("/rainLivePic")
public class RainLivePicController {


    @Autowired
    private IRainLivePicService iRainLivePicService;

    /**
     * 查询专业专项的目录
     *
     * @return
     */
    @GetMapping("/getPic")
    public AjaxResult getPic(@Param("county") String county) {
        List<RainLivePic> pic = iRainLivePicService.getPic(county, true);
        if (pic.size() > 0) {
            return AjaxResult.success().put("data", pic.get(0));
        } else {
            return AjaxResult.error("未查询到数据.");
        }
    }
}

