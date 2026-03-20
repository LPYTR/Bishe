package com.asiainfo.yaqxfw.service.impl;

import com.asiainfo.yaqxfw.entity.HumidityLive;
import com.asiainfo.yaqxfw.mapper.HumidityLiveMapper;
import com.asiainfo.yaqxfw.service.IHumidityLiveService;
import com.asiainfo.yaqxfw.util.AjaxResult;
import com.asiainfo.yaqxfw.util.StringUtils;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 湿度实况 服务实现类
 * </p>
 *
 * @author kms
 * @since 2022-09-02
 */
@Service
public class HumidityLiveServiceImpl extends ServiceImpl<HumidityLiveMapper, HumidityLive> implements IHumidityLiveService {


    @Autowired
    private HumidityLiveMapper humidityLiveMapper;

    @Override
    public AjaxResult getDetail(String county) {
        QueryWrapper<HumidityLive> queryWrapper = new QueryWrapper<HumidityLive>();
        //增加规则1，超过6小时未更新的数据不显示
        queryWrapper.apply("update_time>GETDATE()-0.25");
        if (StringUtils.isNotBlank(county) && !"雅安".equals(county)) {
            if ("经开".equals(county)) {
                queryWrapper.eq("szx", "名山");
            } else {
                queryWrapper.eq("szx", county);
            }
        }
        //优化规则2，气温，湿度，风速的整点数据为缺的，或者值大于101的，都不要显示
        queryWrapper.ge("zdsd", 0);
        queryWrapper.le("zdsd", 100);
        //queryWrapper.ne("zdsd", "缺");
        //queryWrapper.and(wrapper -> wrapper.ge("dqsd", 0).or().ge("zdsd", 0));
        queryWrapper.orderByAsc("szx").orderByAsc("zm");
        List<HumidityLive> humidityLives = humidityLiveMapper.selectList(queryWrapper);

        AjaxResult data = AjaxResult.success().put("data", humidityLives);
        if (humidityLives != null && humidityLives.size() > 0) {
            data.put("collectTime", humidityLives.get(0).getTime());
        }
        return data;
    }


    @Override
    public HumidityLive getHumidityLive(String county, String sName) {
        QueryWrapper<HumidityLive> queryWrapper = new QueryWrapper<HumidityLive>();
        queryWrapper.eq("szx", county);
        if (StringUtils.isBlank(sName)) {
            queryWrapper.like("zm", county); //eq改为like
        } else {
            queryWrapper.like("zm", sName); //eq改为like
        }
        queryWrapper.orderByAsc("szx").orderByAsc("zm");
        List<HumidityLive> humidityLives = humidityLiveMapper.selectList(queryWrapper);
        if (humidityLives != null && humidityLives.size() > 0) {
            return humidityLives.get(0);
        }
        return null;
    }
}
