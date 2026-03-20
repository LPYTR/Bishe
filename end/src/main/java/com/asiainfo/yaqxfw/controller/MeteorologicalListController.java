package com.asiainfo.yaqxfw.controller;


import com.asiainfo.yaqxfw.service.IForestListService;
import com.asiainfo.yaqxfw.service.IMeteorologicalListService;
import com.asiainfo.yaqxfw.util.AjaxResult;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * <p>
 * 气象服务 前端控制器
 * </p>
 *
 * @author kms
 * @since 2022-08-29
 */
@RestController
@RequestMapping("/meteorologicalList")
public class MeteorologicalListController {


    @Autowired
    private IMeteorologicalListService iMeteorologicalListService;


    @Autowired
    private IForestListService iForestListService;

    /**
     * 查询气象服务的列表
     *
     * @return
     */
    @GetMapping("/getList")
    public AjaxResult getList(@Param("name") String name, @Param("county") String county,
                              @Param("beginTime") String beginTime, @Param("endTime") String endTime) {
        return iMeteorologicalListService.getList(name, county, beginTime, endTime, 365 * 24);
    }


    /**
     * 查询气象服务的列表
     *
     * @return
     */
    @GetMapping("/getForestPicList")
    public AjaxResult getForestPicList(@Param("county") String county) {
        return AjaxResult.success().put("data", iForestListService.listAll(county, true, false));
    }

}

