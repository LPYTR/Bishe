package com.asiainfo.yaqxfw.service.impl;

import com.asiainfo.yaqxfw.entity.TemperatureLive;
import com.asiainfo.yaqxfw.mapper.TemperatureLiveMapper;
import com.asiainfo.yaqxfw.service.ITemperatureLiveService;
import com.asiainfo.yaqxfw.util.AjaxResult;
import com.asiainfo.yaqxfw.util.StringUtils;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 气温实况 服务实现类
 * </p>
 *
 * @author kms
 * @since 2022-09-01
 */
@Service
public class TemperatureLiveServiceImpl extends ServiceImpl<TemperatureLiveMapper, TemperatureLive> implements ITemperatureLiveService {


    @Autowired
    private TemperatureLiveMapper temperatureLiveMapper;

    @Override
    public AjaxResult getDetail(String county) {
        QueryWrapper<TemperatureLive> queryWrapper = new QueryWrapper<TemperatureLive>();
        //增加规则1，超过6小时未更新的数据不显示
        queryWrapper.apply("update_time>GETDATE()-0.25");
        //queryWrapper.ge("update_time", DateUtils.parseDateToStr(DateUtils.YYYY_MM_DD_HH_MM_SS, DateUtils.getDateAfterMinute(new Date(), -360)));
        if (StringUtils.isNotBlank(county) && !"雅安".equals(county)) {
            if ("经开".equals(county)) {
                queryWrapper.eq("szx", "名山");
            } else {
                queryWrapper.eq("szx", county);
            }
        }
        //优化规则2，气温，湿度，风速的整点数据为缺的，或者值大于101的，都不要显示
        queryWrapper.le("zdqw", 100);
        //queryWrapper.ne("zdfs", "缺");
        queryWrapper.and(wrapper -> wrapper.ne("dqqw", -1.0).or().ne("zdqw", -1.0));
        queryWrapper.orderByAsc("szx").orderByAsc("zm");
        List<TemperatureLive> temperatureLives = temperatureLiveMapper.selectList(queryWrapper);

        AjaxResult data = AjaxResult.success().put("data", temperatureLives);
        if (temperatureLives != null && temperatureLives.size() > 0) {
            data.put("collectTime", temperatureLives.get(0).getTime());
        }
        return data;
    }

    @Override
    public TemperatureLive getTemperatureLive(String county, String sName) {
        QueryWrapper<TemperatureLive> queryWrapper = new QueryWrapper<TemperatureLive>();
        queryWrapper.eq("szx", county);
        if (StringUtils.isBlank(sName)) {
            queryWrapper.like("zm", county); //eq改为like
        } else {
            queryWrapper.like("zm", sName); //eq改为like
        }
        queryWrapper.orderByAsc("szx").orderByAsc("zm");
        List<TemperatureLive> temperatureLives = temperatureLiveMapper.selectList(queryWrapper);
        if (temperatureLives != null && temperatureLives.size() > 0) {
            return temperatureLives.get(0);
        }
        return null;
    }
}
