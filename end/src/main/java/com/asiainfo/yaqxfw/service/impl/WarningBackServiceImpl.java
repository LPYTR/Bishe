package com.asiainfo.yaqxfw.service.impl;

import com.asiainfo.yaqxfw.entity.DisasterPointInfo;
import com.asiainfo.yaqxfw.entity.ProductInfo;
import com.asiainfo.yaqxfw.entity.WebUser;
import com.asiainfo.yaqxfw.entity.iot.BackInfo;
import com.asiainfo.yaqxfw.mapper.iot.WarningBackMapper;
import com.asiainfo.yaqxfw.service.WarningBackService;
import com.asiainfo.yaqxfw.util.AjaxResult;
import com.asiainfo.yaqxfw.util.TokenProvider;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;


@Slf4j
@Service
public class WarningBackServiceImpl implements WarningBackService {

    @Autowired
    private WarningBackMapper warningBackMapper;
    @Autowired
    private TokenProvider tokenProvider;


    @Override
    public List<BackInfo> getBackInfoByProductId(String productId, String type, String county, String town, String sgroup, Integer isBack) {
        if ("地灾降水短临".equals(type)) {
            type = "地质灾害";
        }
        if ("山洪降水短临".equals(type)) {
            type = "山洪灾害";
        }
        if ("地灾暴雨预警".equals(type)) {
            type = "地质灾害";
        }
        if ("山洪暴雨预警".equals(type)) {
            type = "山洪灾害";
        }
        List<BackInfo> list = warningBackMapper.getBackInfoByProductId(productId, type, county, town, sgroup, isBack);
        return list;
    }

    @Override
    public List<BackInfo> getBackInfoByCondition(String productId, String type, String county, String town, String sgroup, Integer isBack, Integer mode, String msg) {
        List<BackInfo> list = warningBackMapper.getBackInfoByCondition(productId, type, county, town, sgroup, isBack, mode, msg);
        return list;
    }

    @Override
    public int getConfirmedNum(String productId, String type, String county, String town, String sgroup) {
        if ("地灾降水短临".equals(type)) {
            type = "地质灾害";
        }
        if ("山洪降水短临".equals(type)) {
            type = "山洪灾害";
        }
        if ("地灾暴雨预警".equals(type)) {
            type = "地质灾害";
        }
        if ("山洪暴雨预警".equals(type)) {
            type = "山洪灾害";
        }
        int num = warningBackMapper.getConfirmedNum(productId, type, county, town, sgroup);
        return num;
    }

    @Override
    public int getNotConfirmedNum(String productId, String type, String county, String town, String sgroup) {
        if ("地灾降水短临".equals(type)) {
            type = "地质灾害";
        }
        if ("山洪降水短临".equals(type)) {
            type = "山洪灾害";
        }
        if ("地灾暴雨预警".equals(type)) {
            type = "地质灾害";
        }
        if ("山洪暴雨预警".equals(type)) {
            type = "山洪灾害";
        }
        int num = warningBackMapper.getNotConfirmedNum(productId, type, county, town, sgroup);
        return num;
    }

    /**
     * 获取预警回执列表
     */
    @Override
    public AjaxResult getGroundDisaster(Integer pageNum, Integer pageSize,Date start, Date end, String productArea, String productType) {
        /*在这里对数据进行筛选判断*/
        List<ProductInfo> productInfoList = null;
//        if (pageNum != null && pageSize != null)
//            PageHelper.startPage(pageNum, pageSize);
        if (productArea.equals("经开")) {
            productInfoList = warningBackMapper.selectGroundDisaster(start, end, "名山", productType);
        } else if (productArea.equals("雨城")) {
            productInfoList = warningBackMapper.selectGroundDisaster(start, end, "雅安", productType);
        } else {
            productInfoList = warningBackMapper.selectGroundDisaster(start, end, productArea, productType);
        }
//        PageInfo<ProductInfo> productInfoPageInfo = new PageInfo<>(productInfoList);
        AjaxResult result = new AjaxResult();
        result.put("data", productInfoList);
        return result;
    }

}
