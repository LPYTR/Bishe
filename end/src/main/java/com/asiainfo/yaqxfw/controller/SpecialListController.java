package com.asiainfo.yaqxfw.controller;


import com.asiainfo.yaqxfw.service.ISpecialListService;
import com.asiainfo.yaqxfw.util.AjaxResult;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * <p>
 * 专业专项的列表 前端控制器
 * </p>
 *
 * @author kms
 * @since 2022-08-25
 */
@RestController
@RequestMapping("/specialList")
public class SpecialListController {

    @Autowired
    private ISpecialListService iSpecialListService;

    /**
     * 查询专业专项的目录
     *
     * @return
     */
    @GetMapping("/getSpecialList")
    public AjaxResult getSpecialList(@Param("columnId") Integer columnId) {
        return iSpecialListService.getSpecialList(columnId);
    }

}

