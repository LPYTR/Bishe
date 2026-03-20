package com.asiainfo.yaqxfw.service.impl;

import com.asiainfo.yaqxfw.entity.TelPermission;
import com.asiainfo.yaqxfw.mapper.TelPermissionMapper;
import com.asiainfo.yaqxfw.service.ITelPermissionService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 雨量实况监控 服务实现类
 * </p>
 *
 * @author kms
 * @since 2022-09-04
 */
@Service
public class TelPermissionServiceImpl extends ServiceImpl<TelPermissionMapper, TelPermission> implements ITelPermissionService {

    @Autowired
    private TelPermissionMapper telPermissionMapper;

    @Override
    public List<TelPermission> getPermissions(String tel) {
        QueryWrapper<TelPermission> configQueryWrapper = new QueryWrapper<>();
        configQueryWrapper.eq("tel", tel);
        configQueryWrapper.eq("status", "1");
        return telPermissionMapper.selectList(configQueryWrapper);
    }
}
