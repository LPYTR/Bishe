package com.asiainfo.yaqxfw.controller;


import com.asiainfo.yaqxfw.service.ITemperatureLiveService;
import com.asiainfo.yaqxfw.util.AjaxResult;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * <p>
 * 气温实况 前端控制器
 * </p>
 *
 * @author kms
 * @since 2022-09-01
 */
@RestController
@RequestMapping("/temperatureLive")
public class TemperatureLiveController {

    @Autowired
    private ITemperatureLiveService iTemperatureLiveService;


    /**
     * 查询气温实况
     *
     * @return
     */
    @GetMapping("/getDetail")
    public AjaxResult getDetail(@Param("county") String county) {
        return iTemperatureLiveService.getDetail(county);
    }

}

