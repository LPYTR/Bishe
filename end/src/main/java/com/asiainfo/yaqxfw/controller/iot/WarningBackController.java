package com.asiainfo.yaqxfw.controller.iot;

import com.asiainfo.yaqxfw.entity.WebUser;
import com.asiainfo.yaqxfw.entity.iot.BackInfo;
import com.asiainfo.yaqxfw.service.WarningBackService;
import com.asiainfo.yaqxfw.util.AjaxResult;
import com.asiainfo.yaqxfw.util.TokenProvider;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.util.*;


/**
 *闭环管理-预警回执
 *
 * @author GZX、HJG
 * @since 2024-7-9
 */
@RestController
@RequestMapping("/disaster")
@CrossOrigin(origins = "*")
@Slf4j
public class WarningBackController {

    @Autowired
    private WarningBackService warningBackService;
    @Autowired
    private TokenProvider tokenProvider;
    /**
     * 获取预警管理详细页信息
     * @param productId
     * @param type
     * @param county
     * @param town
     * @param sgroup
     * @param isBack
     * @param mode
     * @param msg
     * @return
     */
    @PostMapping("ground/detail")
    private AjaxResult getWarningBackDetail(
            String productId,
            String type,
            String county,
            String town,
            String sgroup,
            Integer isBack,
            Integer mode,
            String msg) {
        List<BackInfo> list;
        if (msg == null || msg.isEmpty()) {
            list = warningBackService.getBackInfoByProductId(productId, type, county, town, sgroup, isBack);
        }else {
            list = warningBackService.getBackInfoByCondition(productId, type, county, town, sgroup, isBack, mode, msg);
        }
        int confirmedNum = warningBackService.getConfirmedNum(productId, type, county, town, sgroup);
        int notConfirmedNum = warningBackService.getNotConfirmedNum(productId, type, county, town, sgroup);
        Map map = new HashMap<>();
        map.put("List", list);
        map.put("confirmedNum", confirmedNum);
        map.put("notConfirmedNum", notConfirmedNum);
        return AjaxResult.success().put("data", map);
    }

    /**
     * 获取预警回执列表
     * @param start 开始时间
     * @param end 结束时间
     * @param productArea 产品区域
     * @return
     */
    @PostMapping(value = "/ground")
    public AjaxResult groundDisaster(
            Integer pageNum,
            Integer pageSize,
            @RequestParam("start") @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date start,
            @RequestParam("end") @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date end,
            @RequestParam("productArea") String productArea,
            @RequestParam("productType") String productType) {
        return warningBackService.getGroundDisaster( pageNum,  pageSize,start, end, productArea, productType);
    }
}
