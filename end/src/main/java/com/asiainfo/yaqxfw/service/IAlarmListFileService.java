package com.asiainfo.yaqxfw.service;

import com.asiainfo.yaqxfw.entity.AlarmListFile;
import com.asiainfo.yaqxfw.util.AjaxResult;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 告警附件表 服务类
 * </p>
 *
 * @author kms
 * @since 2022-09-24
 */
public interface IAlarmListFileService extends IService<AlarmListFile> {

    AjaxResult getFileList(Integer id);

    AjaxResult getAlarmFileList(Integer id);
}
