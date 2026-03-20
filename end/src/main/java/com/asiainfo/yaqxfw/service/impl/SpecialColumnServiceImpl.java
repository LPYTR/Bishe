package com.asiainfo.yaqxfw.service.impl;

import com.asiainfo.yaqxfw.entity.SpecialColumn;
import com.asiainfo.yaqxfw.entity.TelPermission;
import com.asiainfo.yaqxfw.mapper.SpecialColumnMapper;
import com.asiainfo.yaqxfw.service.ISpecialColumnService;
import com.asiainfo.yaqxfw.service.ITelPermissionService;
import com.asiainfo.yaqxfw.util.TokenProvider;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * 专业专项的栏目 服务实现类
 * </p>
 *
 * @author kms
 * @since 2022-08-25
 */
@Service
public class SpecialColumnServiceImpl extends ServiceImpl<SpecialColumnMapper, SpecialColumn> implements ISpecialColumnService {

    @Autowired
    private SpecialColumnMapper specialColumnMapper;

    @Autowired
    private TokenProvider tokenProvider;

    @Autowired
    private ITelPermissionService iTelPermissionService;

    @Override
    public List<SpecialColumn> listAll(boolean checkPermissions) {
        QueryWrapper<SpecialColumn> queryWrapper = new QueryWrapper<SpecialColumn>();
        queryWrapper.eq("status", "1");
        queryWrapper.orderByAsc("id");
        List<SpecialColumn> specialColumns = specialColumnMapper.selectList(queryWrapper);

        if (checkPermissions) {
            //根据用户权限过滤栏目
            String tel = tokenProvider.getLoginUser().getUserId();
            List<TelPermission> telPermissions = iTelPermissionService.getPermissions(tel);
            return specialColumns.stream().filter(specialColumn ->
                    ConfigServiceImpl.containsPermission(telPermissions, specialColumn.getIndustryName()))
                    .collect(Collectors.toList());
        } else {
            return specialColumns;
        }
    }
}
