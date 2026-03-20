package com.asiainfo.yaqxfw.service.impl;

import com.asiainfo.yaqxfw.entity.Config;
import com.asiainfo.yaqxfw.entity.MeteorologicalList;
import com.asiainfo.yaqxfw.mapper.ConfigMapper;
import com.asiainfo.yaqxfw.mapper.MeteorologicalListMapper;
import com.asiainfo.yaqxfw.service.FileUploadService;
import com.asiainfo.yaqxfw.service.IMeteorologicalListService;
import com.asiainfo.yaqxfw.util.AjaxResult;
import com.asiainfo.yaqxfw.util.DateUtils;
import com.asiainfo.yaqxfw.util.StringUtils;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * <p>
 * 专业专项的列表 服务实现类
 * </p>
 *
 * @author kms
 * @since 2022-08-29
 */
@Service
public class MeteorologicalListServiceImpl extends ServiceImpl<MeteorologicalListMapper, MeteorologicalList> implements IMeteorologicalListService {

    @Autowired
    private MeteorologicalListMapper meteorologicalListMapper;

    @Autowired
    private FileUploadService fileUploadService;

    @Autowired
    private ConfigMapper configMapper;

    @Override
    public AjaxResult getList(String name, String county, String beginTime, String endTime, int hours) {
        Config config = getSingleConfigByName(name);
        if (config == null) {
            return AjaxResult.error("无此气象服务产品!");
        }
        //按行政区域，自己查询自己区域内的数据
        QueryWrapper<MeteorologicalList> queryWrapper = new QueryWrapper<MeteorologicalList>();
        queryWrapper.eq("file_name", name);
        if (StringUtils.isNotBlank(county)) {
            if ("经开".equals(county)) {
                queryWrapper.like("county_name", "名山");
            } else if ("雨城".equals(county)) {
                queryWrapper.like("county_name", "雅安");
            } else {
                queryWrapper.like("county_name", county);
            }
        }
        queryWrapper.gt("update_time", DateUtils.addHours(new Date(), -hours));
        if (StringUtils.isNotBlank(beginTime) && StringUtils.isNotBlank(endTime)) {
            queryWrapper.ge("update_time", beginTime + " 00:00:00");
            queryWrapper.le("update_time", endTime + " 23:59:59");
        }
        queryWrapper.orderByDesc("update_time");
        List<MeteorologicalList> list = meteorologicalListMapper.selectList(queryWrapper);
        final int[] numIn24Hours = {0};
        /*if (config.isAlarm()) {
            numIn24Hours[1] = 72;
        } else {
            numIn24Hours[1] = 24;
        }
        Date now = new Date();*/
        list.forEach(item -> {
            {
                //Date d = item.getUpdateTime();
                //if (d.compareTo(DateUtils.getDateAfterMinute(now, -(60 * numIn24Hours[1]))) > 0) {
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
            }
        });
        AjaxResult success = AjaxResult.success();
        success.put("data", list);
        success.put("size", list.size());
        success.put("numIn24Hours", numIn24Hours[0]);
        return success;
    }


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
