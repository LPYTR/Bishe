package com.asiainfo.yaqxfw.service;

import com.asiainfo.yaqxfw.entity.TelPermission;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 雨量实况监控 服务类
 * </p>
 *
 * @author kms
 * @since 2022-09-04
 */
public interface ITelPermissionService extends IService<TelPermission> {

    List<TelPermission> getPermissions(String tel);
}
