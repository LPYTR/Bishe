package com.asiainfo.yaqxfw.service;

import com.asiainfo.yaqxfw.entity.WindLive;
import com.asiainfo.yaqxfw.util.AjaxResult;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 气温实况 服务类
 * </p>
 *
 * @author kms
 * @since 2022-09-02
 */
public interface IWindLiveService extends IService<WindLive> {
    
    AjaxResult getDetail(String county);

    WindLive getWindLive(String county, String sname);
}
