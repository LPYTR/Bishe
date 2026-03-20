package com.asiainfo.yaqxfw.controller;


import com.asiainfo.yaqxfw.service.ISpecialColumnService;
import com.asiainfo.yaqxfw.util.AjaxResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * <p>
 * 专业专项的栏目 前端控制器
 * </p>
 *
 * @author kms
 * @since 2022-08-25
 */
@RestController
@RequestMapping("/specialColumn")
public class SpecialColumnController {


    @Autowired
    private ISpecialColumnService iSpecialColumnService;

    /**
     * 查询专业专项的目录
     *
     * @return
     */
    @GetMapping("/list")
    public AjaxResult listAll() {
        return AjaxResult.success().put("data", iSpecialColumnService.listAll(true));
    }
}

