package com.asiainfo.yaqxfw.service.impl;

import com.asiainfo.yaqxfw.entity.PicRelaUrl;
import com.asiainfo.yaqxfw.mapper.PicRelaUrlMapper;
import com.asiainfo.yaqxfw.service.FileUploadService;
import com.asiainfo.yaqxfw.service.IPicRelaUrlService;
import com.asiainfo.yaqxfw.util.AjaxResult;
import com.asiainfo.yaqxfw.util.StringUtils;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 页面上使用的图片映射关系 服务实现类
 * </p>
 *
 * @author kms
 * @since 2022-09-18
 */
@Service
public class PicRelaUrlServiceImpl extends ServiceImpl<PicRelaUrlMapper, PicRelaUrl> implements IPicRelaUrlService {

    @Autowired
    private PicRelaUrlMapper picRelaUrlMapper;


    @Autowired
    private FileUploadService fileUploadService;

    @Override
    public AjaxResult getPicUrl(String picType, String level) {
        QueryWrapper<PicRelaUrl> queryWrapper = new QueryWrapper<PicRelaUrl>();
        queryWrapper.eq("pic_type", picType);
        if (StringUtils.isNotBlank(level)) {
            queryWrapper.eq("level", level);
        }
        List<PicRelaUrl> picRelaUrls = picRelaUrlMapper.selectList(queryWrapper);
        picRelaUrls.forEach(item -> {
            if (StringUtils.isNotBlank(item.getPicName())) {
                try {
                    item.setPicUrl(fileUploadService.getPresignedObjectUrl(item.getPicName()));
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
        return AjaxResult.success().put("data", picRelaUrls);
    }
}
