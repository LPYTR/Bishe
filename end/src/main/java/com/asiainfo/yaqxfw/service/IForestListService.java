package com.asiainfo.yaqxfw.service;

import com.asiainfo.yaqxfw.entity.ForestList;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 森林火险10天天气预报 服务类
 * </p>
 *
 * @author kms
 * @since 2022-09-26
 */
public interface IForestListService extends IService<ForestList> {
    List<ForestList> listAll(String county, boolean checkPermissions, boolean searchAll);
}
