package com.asiainfo.yaqxfw.service.impl;

import com.asiainfo.yaqxfw.entity.WeatherRadar;
import com.asiainfo.yaqxfw.mapper.WeatherRadarMapper;
import com.asiainfo.yaqxfw.service.FileUploadService;
import com.asiainfo.yaqxfw.service.IWeatherRadarService;
import com.asiainfo.yaqxfw.util.StringUtils;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 天气雷达文件详情 服务实现类
 * </p>
 *
 * @author kms
 * @since 2022-08-26
 */
@Service
public class WeatherRadarServiceImpl extends ServiceImpl<WeatherRadarMapper, WeatherRadar> implements IWeatherRadarService {

    @Autowired
    private WeatherRadarMapper weatherRadarMapper;

    @Autowired
    private FileUploadService fileUploadService;


    @Override
    public List<WeatherRadar> listALL(boolean transMinioUrl) {
        QueryWrapper<WeatherRadar> queryWrapper = new QueryWrapper<WeatherRadar>();
        queryWrapper.eq("status", "1");
        queryWrapper.orderByAsc("id");
        List<WeatherRadar> weatherRadars = weatherRadarMapper.selectList(queryWrapper);
        if (transMinioUrl) {
            weatherRadars.forEach(item -> {
                if (StringUtils.isNotBlank(item.getMinioUrl())) {
                    try {
                        item.setMinioUrl(fileUploadService.getPresignedObjectUrl(item.getMinioUrl()));
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            });
        }
        return weatherRadars;
    }
}
