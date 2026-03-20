package com.asiainfo.yaqxfw.service;

import com.asiainfo.yaqxfw.entity.PicRelaUrl;
import com.asiainfo.yaqxfw.util.AjaxResult;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 页面上使用的图片映射关系 服务类
 * </p>
 *
 * @author kms
 * @since 2022-09-18
 */
public interface IPicRelaUrlService extends IService<PicRelaUrl> {

    AjaxResult getPicUrl(String picType, String level);
}
