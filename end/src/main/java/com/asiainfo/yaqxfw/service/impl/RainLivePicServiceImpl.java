package com.asiainfo.yaqxfw.service.impl;

import com.asiainfo.yaqxfw.entity.RainLivePic;
import com.asiainfo.yaqxfw.mapper.RainLivePicMapper;
import com.asiainfo.yaqxfw.service.FileUploadService;
import com.asiainfo.yaqxfw.service.IRainLivePicService;
import com.asiainfo.yaqxfw.util.StringUtils;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 专业专项的栏目 服务实现类
 * </p>
 *
 * @author kms
 * @since 2022-08-25
 */
@Service
public class RainLivePicServiceImpl extends ServiceImpl<RainLivePicMapper, RainLivePic> implements IRainLivePicService {

    @Autowired
    private RainLivePicMapper rainLivePicMapper;

    @Autowired
    private FileUploadService fileUploadService;

    @Override
    public List<RainLivePic> getPic(String county, boolean transUrl) {
        QueryWrapper<RainLivePic> queryWrapper = new QueryWrapper<RainLivePic>();
        if (StringUtils.isNotBlank(county)) {
            queryWrapper.eq("county", county);
        }
        queryWrapper.eq("status", "1");
        List<RainLivePic> rainLivePics = rainLivePicMapper.selectList(queryWrapper);
        if (transUrl) {
            rainLivePics.forEach(item -> {
                {
                    if (StringUtils.isNotBlank(item.getMinioUrl())) {
                        try {
                            item.setMinioUrl(fileUploadService.getPresignedObjectUrl(item.getMinioUrl()));
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }
            });
        }
        return rainLivePics;
    }
}
