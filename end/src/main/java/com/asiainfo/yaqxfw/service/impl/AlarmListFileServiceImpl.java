package com.asiainfo.yaqxfw.service.impl;

import com.asiainfo.yaqxfw.entity.AlarmListFile;
import com.asiainfo.yaqxfw.mapper.AlarmListFileMapper;
import com.asiainfo.yaqxfw.service.FileUploadService;
import com.asiainfo.yaqxfw.service.IAlarmListFileService;
import com.asiainfo.yaqxfw.util.AjaxResult;
import com.asiainfo.yaqxfw.util.StringUtils;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 告警附件表 服务实现类
 * </p>
 *
 * @author kms
 * @since 2022-09-24
 */
@Service
public class AlarmListFileServiceImpl extends ServiceImpl<AlarmListFileMapper, AlarmListFile> implements IAlarmListFileService {

    @Autowired
    private AlarmListFileMapper alarmListFileMapper;

    @Autowired
    private FileUploadService fileUploadService;

    @Override
    public AjaxResult getFileList(Integer id) {
        QueryWrapper<AlarmListFile> queryWrapper = new QueryWrapper<AlarmListFile>();
        queryWrapper.eq("id", id);
        queryWrapper.orderByAsc("insert_time");
        List<AlarmListFile> list = alarmListFileMapper.selectList(queryWrapper);
        list.forEach(item -> {
            {
                if (StringUtils.isNotBlank(item.getMinioUrl())) {
                    try {
                        item.setMinioUrl(fileUploadService.getPresignedObjectUrl(item.getMinioUrl()));
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        });
        return AjaxResult.success().put("data", list);
    }
    @Override
    public AjaxResult getAlarmFileList(Integer id) {
        QueryWrapper<AlarmListFile> queryWrapper = new QueryWrapper<AlarmListFile>();
        queryWrapper.eq("id", id);
        queryWrapper.orderByAsc("insert_time");
        List<AlarmListFile> list = alarmListFileMapper.selectList(queryWrapper);
        AlarmListFile alarmListFile = list.get(0);
        if (StringUtils.isNotBlank(alarmListFile.getMinioUrl())) {
            try {
                alarmListFile.setMinioUrl(fileUploadService.getPresignedObjectUrl(alarmListFile.getMinioUrl()));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        if (alarmListFile.getActionName().equals("解除")) {
            alarmListFile.setActionName("已解除");
        } else {
            alarmListFile.setActionName("预警中");
        }
        return AjaxResult.success().put("data", alarmListFile);
    }
}
