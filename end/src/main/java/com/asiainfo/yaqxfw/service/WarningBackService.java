package com.asiainfo.yaqxfw.service;

import com.asiainfo.yaqxfw.entity.iot.BackInfo;
import com.asiainfo.yaqxfw.util.AjaxResult;
import com.github.pagehelper.PageInfo;

import java.util.Date;
import java.util.List;

public interface WarningBackService {

    List<BackInfo> getBackInfoByProductId(String productId, String type, String county, String town, String sgroup, Integer isBack);

    List<BackInfo> getBackInfoByCondition(String productId, String type, String county, String town, String sgroup, Integer isBack, Integer mode, String msg);

    int getConfirmedNum(String productId, String type, String county, String town, String sgroup);

    int getNotConfirmedNum(String productId, String type, String county, String town, String sgroup);

    /**
     * 获取预警回执列表
     */
    AjaxResult getGroundDisaster(Integer pageNum, Integer pageSize,Date start, Date end, String productArea, String productType);

}
