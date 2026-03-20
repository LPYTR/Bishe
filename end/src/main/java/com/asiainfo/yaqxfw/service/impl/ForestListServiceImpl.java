package com.asiainfo.yaqxfw.service.impl;

import com.asiainfo.yaqxfw.entity.ForestList;
import com.asiainfo.yaqxfw.mapper.ForestListMapper;
import com.asiainfo.yaqxfw.service.FileUploadService;
import com.asiainfo.yaqxfw.service.IForestListService;
import com.asiainfo.yaqxfw.util.StringUtils;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 森林火险10天天气预报 服务实现类
 * </p>
 *
 * @author kms
 * @since 2022-09-26
 */
@Service
public class ForestListServiceImpl extends ServiceImpl<ForestListMapper, ForestList> implements IForestListService {

    @Autowired
    private ForestListMapper forestListMapper;

    @Autowired
    private FileUploadService fileUploadService;

    @Override
    public List<ForestList> listAll(String county, boolean checkPermissions, boolean searchAll) {
        QueryWrapper<ForestList> queryWrapper = new QueryWrapper<ForestList>();
        if (!searchAll) {
            if (StringUtils.isNotBlank(county)) {
                queryWrapper.eq("county_name", county);
            } else {
                queryWrapper.eq("county_name", "雅安");
            }
        }

        List<ForestList> forestLists = forestListMapper.selectList(queryWrapper);

        if (checkPermissions) {
            forestLists.forEach(item -> {
                if (StringUtils.isNotBlank(item.getMinioUrl())) {
                    try {
                        item.setMinioUrl(fileUploadService.getPresignedObjectUrl(item.getMinioUrl()));
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            });
        }
        return forestLists;
    }
}
