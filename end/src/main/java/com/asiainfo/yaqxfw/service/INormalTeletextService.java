package com.asiainfo.yaqxfw.service;


import com.asiainfo.yaqxfw.entity.NormalTeletext;
import com.asiainfo.yaqxfw.util.AjaxResult;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 普通模式图文列表 服务类
 * </p>
 *
 * @author kms
 * @since 2022-08-23
 */
public interface INormalTeletextService extends IService<NormalTeletext> {

    AjaxResult getNormalTeletext(String type);
}
