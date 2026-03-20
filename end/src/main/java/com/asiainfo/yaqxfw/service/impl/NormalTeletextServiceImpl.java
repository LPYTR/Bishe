package com.asiainfo.yaqxfw.service.impl;

import com.asiainfo.yaqxfw.entity.NormalTeletext;
import com.asiainfo.yaqxfw.mapper.NormalTeletextMapper;
import com.asiainfo.yaqxfw.service.INormalTeletextService;
import com.asiainfo.yaqxfw.util.AjaxResult;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 普通模式图文列表 服务实现类
 * </p>
 *
 * @author kms
 * @since 2022-08-23
 */
@Service
public class NormalTeletextServiceImpl extends ServiceImpl<NormalTeletextMapper, NormalTeletext> implements INormalTeletextService {

    @Autowired
    private NormalTeletextMapper normalTeletextMapper;

    @Override
    public AjaxResult getNormalTeletext(String type) {
        // 参数校验
        QueryWrapper<NormalTeletext> queryWrapper = new QueryWrapper<NormalTeletext>();
        queryWrapper.eq("type", type);
        queryWrapper.orderByDesc("id");
        return AjaxResult.success().put("data", normalTeletextMapper.selectList(queryWrapper));
    }
}
