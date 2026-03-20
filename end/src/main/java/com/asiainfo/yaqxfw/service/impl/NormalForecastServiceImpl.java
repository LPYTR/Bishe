package com.asiainfo.yaqxfw.service.impl;

import com.asiainfo.yaqxfw.entity.NormalForecast;
import com.asiainfo.yaqxfw.mapper.NormalForecastMapper;
import com.asiainfo.yaqxfw.service.INormalForecastService;
import com.asiainfo.yaqxfw.util.AjaxResult;
import com.asiainfo.yaqxfw.util.DateUtils;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 未来7天的各区县的天气预报数据 服务实现类
 * </p>
 *
 * @author kms
 * @since 2022-08-24
 */
@Service
public class NormalForecastServiceImpl extends ServiceImpl<NormalForecastMapper, NormalForecast> implements INormalForecastService {


    @Autowired
    private NormalForecastMapper normalForecastMapper;

    @Override
    public AjaxResult getNormalForecast(String county) {
        // 参数校验
        QueryWrapper<NormalForecast> queryWrapper = new QueryWrapper<NormalForecast>();
        queryWrapper.eq("county", county);
        //查当天及之后7天的数据
        String[] dates = new String[8];
        for (int i = 0; i < 8; i++) {
            String date = DateUtils.getMMdd(i);
            dates[i] = date;
        }
        queryWrapper.in("date", dates);
        queryWrapper.orderByAsc("date");
        List<NormalForecast> forecasts = normalForecastMapper.selectList(queryWrapper);
        return AjaxResult.success().put("data", forecasts);
    }
}
