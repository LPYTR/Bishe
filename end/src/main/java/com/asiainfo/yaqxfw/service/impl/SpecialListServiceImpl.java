package com.asiainfo.yaqxfw.service.impl;

import com.asiainfo.yaqxfw.entity.SpecialList;
import com.asiainfo.yaqxfw.mapper.SpecialListMapper;
import com.asiainfo.yaqxfw.service.FileUploadService;
import com.asiainfo.yaqxfw.service.ISpecialListService;
import com.asiainfo.yaqxfw.util.AjaxResult;
import com.asiainfo.yaqxfw.util.DateUtils;
import com.asiainfo.yaqxfw.util.StringUtils;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * <p>
 * 专业专项的列表 服务实现类
 * </p>
 *
 * @author kms
 * @since 2022-08-25
 */
@Service
public class SpecialListServiceImpl extends ServiceImpl<SpecialListMapper, SpecialList> implements ISpecialListService {

    @Autowired
    private SpecialListMapper specialListMapper;


    @Autowired
    private FileUploadService fileUploadService;

    @Override
    public AjaxResult getSpecialList(Integer columnId) {
        QueryWrapper<SpecialList> queryWrapper = new QueryWrapper<SpecialList>();
        queryWrapper.eq("column_id", columnId);
        queryWrapper.gt("update_time", DateUtils.addDays(new Date(), -365));
        queryWrapper.orderByDesc("update_time");
        List<SpecialList> specialLists = specialListMapper.selectList(queryWrapper);
        final int[] numIn24Hours = {0};
        Date now = new Date();
        specialLists.forEach(item -> {
            {
                Date d = item.getUpdateTime();
                if (d.compareTo(DateUtils.getDateAfterMinute(now, -24 * 60)) > 0) {
                    numIn24Hours[0] = numIn24Hours[0] + 1;
                }
                if (StringUtils.isNotBlank(item.getMinioUrl())) {
                    try {
                        item.setMinioUrl(fileUploadService.getPresignedObjectUrl(item.getMinioUrl()));
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        });
        AjaxResult success = AjaxResult.success();
        success.put("data", specialLists);
        success.put("size", specialLists.size());
        success.put("numIn24Hours", numIn24Hours[0]);
        return success;
    }
}
