package com.asiainfo.yaqxfw.service;

import com.asiainfo.yaqxfw.entity.LightingPic;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 雷电图 服务类
 * </p>
 *
 * @author kms
 * @since 2022-09-08
 */
public interface ILightingPicService extends IService<LightingPic> {
    List<LightingPic> listAll(boolean transMinioUrl);
}
