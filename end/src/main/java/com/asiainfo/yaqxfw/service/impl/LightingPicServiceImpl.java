package com.asiainfo.yaqxfw.service.impl;

import com.asiainfo.yaqxfw.entity.LightingPic;
import com.asiainfo.yaqxfw.mapper.LightingPicMapper;
import com.asiainfo.yaqxfw.service.FileUploadService;
import com.asiainfo.yaqxfw.service.ILightingPicService;
import com.asiainfo.yaqxfw.util.StringUtils;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 雷电图 服务实现类
 * </p>
 *
 * @author kms
 * @since 2022-09-08
 */
@Service
public class LightingPicServiceImpl extends ServiceImpl<LightingPicMapper, LightingPic> implements ILightingPicService {

    @Autowired
    private LightingPicMapper lightingPicMapper;

    @Autowired
    private FileUploadService fileUploadService;

    @Override
    public List<LightingPic> listAll(boolean transMinioUrl) {
        QueryWrapper<LightingPic> queryWrapper = new QueryWrapper<LightingPic>();
        queryWrapper.eq("status", "1");
        queryWrapper.orderByAsc("id");
        List<LightingPic> lightingPics = lightingPicMapper.selectList(queryWrapper);
        if (transMinioUrl) {
            lightingPics.forEach(item -> {
                if (StringUtils.isNotBlank(item.getMinioUrl())) {
                    try {
                        item.setMinioUrl(fileUploadService.getPresignedObjectUrl(item.getMinioUrl()));
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            });
        }
        return lightingPics;
    }

}
