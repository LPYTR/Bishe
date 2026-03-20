package com.asiainfo.yaqxfw.service;

import com.asiainfo.yaqxfw.entity.AlarmList;
import com.asiainfo.yaqxfw.util.AjaxResult;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 告警列表 服务类
 * </p>
 *
 * @author kms
 * @since 2022-08-30
 */
public interface IAlarmListService extends IService<AlarmList> {

    AjaxResult getList(String name, String county, String beginTime, String endTime, int days);
    AjaxResult getAlarmList(String name, String county, String beginTime, String endTime, int days);

    List<AlarmList> get24HoursAlarm(String name);

}
