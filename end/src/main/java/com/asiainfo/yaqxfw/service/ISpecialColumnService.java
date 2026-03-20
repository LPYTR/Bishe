package com.asiainfo.yaqxfw.service;

import com.asiainfo.yaqxfw.entity.SpecialColumn;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 专业专项的栏目 服务类
 * </p>
 *
 * @author kms
 * @since 2022-08-25
 */
public interface ISpecialColumnService extends IService<SpecialColumn> {

    List<SpecialColumn> listAll(boolean checkPermissions);
}
