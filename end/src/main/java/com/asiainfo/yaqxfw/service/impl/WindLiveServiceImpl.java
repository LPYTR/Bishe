package com.asiainfo.yaqxfw.service.impl;

import com.asiainfo.yaqxfw.entity.WindLive;
import com.asiainfo.yaqxfw.mapper.WindLiveMapper;
import com.asiainfo.yaqxfw.service.IWindLiveService;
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
 * @since 2022-09-02
 */
@Service
public class WindLiveServiceImpl extends ServiceImpl<WindLiveMapper, WindLive> implements IWindLiveService {


    @Autowired
    private WindLiveMapper windLiveMapper;

    @Override
    public AjaxResult getDetail(String county) {
        QueryWrapper<WindLive> queryWrapper = new QueryWrapper<WindLive>();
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
        queryWrapper.ge("zdfs", 0);
        queryWrapper.le("zdfs", 100);
        //queryWrapper.ne("zdfs", "缺");
        //queryWrapper.ge("dqfs",0);
        queryWrapper.orderByAsc("szx").orderByAsc("zm");
        List<WindLive> windLives = windLiveMapper.selectList(queryWrapper);

        AjaxResult data = AjaxResult.success().put("data", windLives);
        if (windLives != null && windLives.size() > 0) {
            data.put("collectTime", windLives.get(0).getTime());
        }
        return data;
    }


    @Override
    public WindLive getWindLive(String county, String sName) {
        QueryWrapper<WindLive> queryWrapper = new QueryWrapper<WindLive>();
        queryWrapper.eq("szx", county);
        if (StringUtils.isBlank(sName)) {
            queryWrapper.like("zm", county); //eq改为like
        } else {
            queryWrapper.like("zm", sName); //eq改为like
        }
        queryWrapper.orderByAsc("szx").orderByAsc("zm");
        List<WindLive> windLives = windLiveMapper.selectList(queryWrapper);
        if (windLives != null && windLives.size() > 0) {
            return windLives.get(0);
        }
        return null;
    }
}
