package com.asiainfo.yaqxfw.controller;


import com.asiainfo.yaqxfw.service.ITownService;
import com.asiainfo.yaqxfw.util.AjaxResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * <p>
 * 前端控制器
 * </p>
 *
 * @author LinPeng
 * @since 2022-08-12
 */
@RestController
@RequestMapping("/town")
@Slf4j
public class TownController {
    @Autowired
    private ITownService iTownService;

    /**
     * 查询所有市、县区、乡镇
     *
     * @return
     */
    @GetMapping("/list")
    public AjaxResult list() {
        log.info("查询所有市、县区、乡镇");
        return iTownService.selectAll();
    }

    @GetMapping("/Weatherlist")
    public AjaxResult Weatherlist(@RequestParam("county") String county) {
        log.info("查询所有市、县区、乡镇");
        return iTownService.selectCounty(county);
    }


    @GetMapping("/selectAllCounty")
    public AjaxResult selectAllCounty() {
        log.info("查询所有县");
        return iTownService.selectAllCounty();
    }


    @GetMapping("/selectTownsByCounty")
    public AjaxResult selectTownsByCounty(@RequestParam("county") String county) {
        log.info("查询一个县下面的镇");
        return iTownService.selectTownsByCounty(county);
    }
}

