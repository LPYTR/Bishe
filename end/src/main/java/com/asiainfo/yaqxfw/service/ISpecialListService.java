package com.asiainfo.yaqxfw.service;

import com.asiainfo.yaqxfw.entity.SpecialList;
import com.asiainfo.yaqxfw.util.AjaxResult;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 专业专项的列表 服务类
 * </p>
 *
 * @author kms
 * @since 2022-08-25
 */
public interface ISpecialListService extends IService<SpecialList> {
    AjaxResult getSpecialList(Integer columnId);
}
