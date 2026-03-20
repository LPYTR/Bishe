package com.asiainfo.yaqxfw.controller;


import com.asiainfo.yaqxfw.service.IPicRelaUrlService;
import com.asiainfo.yaqxfw.util.AjaxResult;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * <p>
 * 页面上使用的图片映射关系 前端控制器
 * </p>
 *
 * @author kms
 * @since 2022-09-18
 */
@RestController
@RequestMapping("/picRelaUrl")
public class PicRelaUrlController {


    @Autowired
    private IPicRelaUrlService iPicRelaUrlService;


    /**
     * 查询预警的图片地址
     *
     * @return
     */
    @GetMapping("/getAlarmPicUrl")
    public AjaxResult getPic(@Param("picType") String picType, @Param("level") String level) {
        return iPicRelaUrlService.getPicUrl(picType, level);
    }


    /**
     * 查询天气预报的图片地址
     *
     * @return
     */
    @GetMapping("/getWeatherPicUrl")
    public AjaxResult getPic(@Param("picType") String picType) {
        return iPicRelaUrlService.getPicUrl(picType, null);
    }
}

