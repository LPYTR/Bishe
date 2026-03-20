package com.asiainfo.yaqxfw.controller;


import com.asiainfo.yaqxfw.service.IAlarmListFileService;
import com.asiainfo.yaqxfw.service.IAlarmListService;
import com.asiainfo.yaqxfw.util.AjaxResult;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * <p>
 * 告警列表 前端控制器
 * </p>
 *
 * @author kms
 * @since 2022-08-30
 */
@RestController
@RequestMapping("/alarmList")
public class AlarmListController {


    @Autowired
    private IAlarmListService iAlarmListService;

    @Autowired
    private IAlarmListFileService iAlarmListFileService;

    /**
     * 查询预警列表
     *
     * @return
     */
    @GetMapping("/getAlarmList")
    public AjaxResult getAlarmList(@Param("name") String name, @Param("county") String county,
                              @Param("beginTime") String beginTime, @Param("endTime") String endTime) {
        if (name.contains("预警")) {
            name = "预警";
        } else if (name.contains("预警信号")) {
            name = "预警信号";
        }
        return iAlarmListService.getAlarmList(name, county, beginTime, endTime, 365);
    }
    /**
     * 查询预警列表
     *
     * @return
     */
    @GetMapping("/getAlarmFileList")
    public AjaxResult getAlarmFileList(@Param("id") Integer id) {
        return iAlarmListFileService.getAlarmFileList(id);
    }

    /**
     * 查询预警列表
     *
     * @return
     */
    @GetMapping("/getList")
    public AjaxResult getList(@Param("name") String name, @Param("county") String county,
                              @Param("beginTime") String beginTime, @Param("endTime") String endTime) {
        return iAlarmListService.getList(name, county, beginTime, endTime, 365);
    }

    /**
     * 查询预警列表
     *
     * @return
     */
    @GetMapping("/getFileList")
    public AjaxResult getFileList(@Param("id") Integer id) {
        return iAlarmListFileService.getFileList(id);
    }

}

