package com.asiainfo.yaqxfw.service.impl;

import com.asiainfo.yaqxfw.entity.AlarmList;
import com.asiainfo.yaqxfw.entity.Config;
import com.asiainfo.yaqxfw.entity.PicRelaUrl;
import com.asiainfo.yaqxfw.mapper.AlarmListMapper;
import com.asiainfo.yaqxfw.mapper.ConfigMapper;
import com.asiainfo.yaqxfw.service.FileUploadService;
import com.asiainfo.yaqxfw.service.IAlarmListService;
import com.asiainfo.yaqxfw.service.IPicRelaUrlService;
import com.asiainfo.yaqxfw.util.AjaxResult;
import com.asiainfo.yaqxfw.util.DateUtils;
import com.asiainfo.yaqxfw.util.StringUtils;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * <p>
 * 告警列表 服务实现类
 * </p>
 *
 * @author kms
 * @since 2022-08-30
 */
@Service
public class AlarmListServiceImpl extends ServiceImpl<AlarmListMapper, AlarmList> implements IAlarmListService {

    @Autowired
    private AlarmListMapper alarmListMapper;

    @Autowired
    private FileUploadService fileUploadService;

    @Autowired
    private ConfigMapper configMapper;
    @Autowired
    private IPicRelaUrlService iPicRelaUrlService;

    @Override
    public AjaxResult getList(String name, String county, String beginTime, String endTime, int days) {
        Config config = getSingleConfigByName(name);
        if (config == null) {
            return AjaxResult.error("无此预警产品!");
        }
        //按行政区域，自己查询自己区域内的数据
        QueryWrapper<AlarmList> queryWrapper = new QueryWrapper<AlarmList>();
        if (StringUtils.isNotBlank(county)) {
            if ("经开".equals(county)) {
                queryWrapper.like("county_name", "名山");
            } else if ("雨城".equals(county)) {
                queryWrapper.like("county_name", "雅安");
            } else {
                queryWrapper.like("county_name", county);
            }
        }
        queryWrapper.eq("file_name", name);
        queryWrapper.gt("update_time", DateUtils.addDays(new Date(), -days));
        if (StringUtils.isNotBlank(beginTime) && StringUtils.isNotBlank(endTime)) {
            queryWrapper.ge("update_time", beginTime + " 00:00:00");
            queryWrapper.le("update_time", endTime + " 23:59:59");
        }
        queryWrapper.orderByDesc("update_time");
        List<AlarmList> list = alarmListMapper.selectList(queryWrapper);
        //统计状态提醒的数量
        //灾害性短临天气预报12小时.
        //重大气象信息专报168小时
        //其它24小时
        final int[] numIn24Hours = {0};
        /*if (config.isZHDLPreBoard()) {
            numIn24Hours[1] = 12;
        } else {
            numIn24Hours[1] = 24;
        }
        Date now = new Date();*/
        boolean is24hUpdate = false;
        for (AlarmList item : list) {
            if ("1".equals(item.getPromptStatus())) {
                numIn24Hours[0] = numIn24Hours[0] + 1;
            }
            if (StringUtils.isNotBlank(item.getMinioUrl())) {
                try {
                    item.setMinioUrl(fileUploadService.getPresignedObjectUrl(item.getMinioUrl()));
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            //获取图标地址
            item.setPicRelaUrl((List<PicRelaUrl>) iPicRelaUrlService.getPicUrl(item.getAlarmName(), item.getLevelName()).get("data"));
            if(is24hUpdate){
                continue;//24小时内有更新则不赋值
            }
            is24hUpdate = isAfter24Hours(item.getUpdateTime());
        }
        AjaxResult success = AjaxResult.success();
        success.put("data", list);
        success.put("size", list.size());
        success.put("numIn24Hours", numIn24Hours[0]);
        success.put("is24hUpdate", is24hUpdate);
        return success;
    }

    @Override
    public AjaxResult getAlarmList(String name, String county, String beginTime, String endTime, int days) {
        Config config = getSingleConfigByName(name);
        if (config == null) {
            return AjaxResult.error("无此预警产品!");
        }
        //按行政区域，自己查询自己区域内的数据
        QueryWrapper<AlarmList> queryWrapper = new QueryWrapper<AlarmList>();
        if (StringUtils.isNotBlank(county)) {
            if ("经开".equals(county)) {
                queryWrapper.like("county_name", "名山");
            } else if ("雨城".equals(county)) {
                queryWrapper.like("county_name", "雅安");
            } else {
                queryWrapper.like("county_name", county);
            }
        }
        queryWrapper.eq("file_name", name);
        queryWrapper.gt("update_time", DateUtils.addDays(new Date(), -days));
        if (StringUtils.isNotBlank(beginTime) && StringUtils.isNotBlank(endTime)) {
            queryWrapper.ge("update_time", beginTime + " 00:00:00");
            queryWrapper.le("update_time", endTime + " 23:59:59");
        }
        queryWrapper.orderByDesc("file_time");
        List<AlarmList> list = alarmListMapper.selectList(queryWrapper);
        final int[] numIn24Hours = {0};
        boolean is24hUpdate = false;
        for (AlarmList item : list) {
            if ("1".equals(item.getPromptStatus())) {
                numIn24Hours[0] = numIn24Hours[0] + 1;
            }
            if (item.getActionName().equals("解除")) {
                item.setActionName("已解除");
            } else {
                item.setActionName("预警中");
            }
            if (StringUtils.isNotBlank(item.getMinioUrl())) {
                try {
                    item.setMinioUrl(fileUploadService.getPresignedObjectUrl(item.getMinioUrl()));
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            //获取图标地址
            List<PicRelaUrl> tmp = (List<PicRelaUrl>) iPicRelaUrlService.getPicUrl(item.getAlarmName(), item.getLevelName()).get("data");
            if (tmp.size()>0 && tmp.get(0).getPicUrl() != null ) {
                item.setUrl(tmp.get(0).getPicUrl());
            }else {
                item.setUrl(null);
            }
            if(is24hUpdate){
                continue;//24小时内有更新则不赋值
            }
            is24hUpdate = isAfter24Hours(item.getUpdateTime());
        }
        AjaxResult success = AjaxResult.success();
        success.put("data", list);
        success.put("size", list.size());
        success.put("numIn24Hours", numIn24Hours[0]);
        success.put("is24hUpdate", is24hUpdate);
        return success;
    }
    public boolean isAfter24Hours(Date date) {
        Date today = new Date();//获取今天的日期
        Calendar c = Calendar.getInstance();
        c.setTime(today);
        c.add(Calendar.DAY_OF_MONTH, -1);
        Date yesterday = c.getTime();//这是昨天
        return date.after(yesterday);
    }

    @Override
    public List<AlarmList> get24HoursAlarm(String name) {
        QueryWrapper<AlarmList> queryWrapper = new QueryWrapper<AlarmList>();
        queryWrapper.eq("status", "0");
        if (name.indexOf("雨城") >= 0) {
            queryWrapper.like("county_name", "雅安");
        } else if (name.indexOf("经开") >= 0) {
            queryWrapper.like("county_name", "名山");
        } else {
            queryWrapper.like("county_name", name);
        }

        queryWrapper.and(wrapper -> wrapper.eq("file_code", "WARN").gt("update_time", DateUtils.addDays(new Date(), -1))
                .or().eq("file_code", "ALRM").gt("update_time", DateUtils.addDays(new Date(), -3)));

        queryWrapper.orderByAsc("county_name").orderByAsc("alarm_name").orderByAsc("level_name").orderByDesc("update_time");
        List<AlarmList> alarmLists = alarmListMapper.selectList(queryWrapper);
        List<AlarmList> returnList = new ArrayList<AlarmList>();
        if (alarmLists != null && alarmLists.size() > 0) {
            returnList.add(alarmLists.get(0));
        }
        for (int i = 1; i < alarmLists.size(); i++) {
            if (!alarmLists.get(i).getCountyName().equals(alarmLists.get(i - 1).getCountyName())
                    || !alarmLists.get(i).getAlarmName().equals(alarmLists.get(i - 1).getAlarmName())
                    || !alarmLists.get(i).getLevelName().equals(alarmLists.get(i - 1).getLevelName())) {
                returnList.add(alarmLists.get(i));
            }
        }
        return returnList;
    }

    /**
     * 根据name获取单个config 包括type,name,code
     * @param name
     * @return
     */
    private Config getSingleConfigByName(String name) {
        QueryWrapper<Config> configQueryWrapper = new QueryWrapper<>();
        configQueryWrapper.eq("name", name);
        configQueryWrapper.orderByDesc("id");
        List<Config> configs = configMapper.selectList(configQueryWrapper);
        if (configs != null && configs.size() > 0) {
            return configs.get(0);
        }
        return null;
    }
}
