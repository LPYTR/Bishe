package com.asiainfo.yaqxfw.service.iot.impl;

import com.asiainfo.yaqxfw.entity.ProductInfo;
import com.asiainfo.yaqxfw.entity.iot.RainDisaster;
import com.asiainfo.yaqxfw.mapper.iot.DisasterWarningMapper;
import com.asiainfo.yaqxfw.service.iot.DisasterWarningService;
import com.asiainfo.yaqxfw.util.AjaxResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.annotation.AccessType;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

/**
 * 闭环管理--各类灾害预警回执
 * @author hjg
 * @since 2024-07-06
 */
@Service
public class DisasterWarningServiceImpl implements DisasterWarningService {
    @Autowired
    private DisasterWarningMapper disasterWarningMapper;
    /**
     * 地灾预警
     */
    @Override
    public AjaxResult getGroundDisaster(Date start, Date end, String productArea, String productType) {
        /*在这里对数据进行筛选判断*/
        List<ProductInfo> productInfoList = null;
        if (productArea.equals("经开")) {
            productInfoList = disasterWarningMapper.selectGroundDisaster(start, end, "名山", productType);
        } else if (productArea.equals("雨城")) {
            productInfoList = disasterWarningMapper.selectGroundDisaster(start, end, "雅安", productType);
        } else {
            productInfoList = disasterWarningMapper.selectGroundDisaster(start, end, productArea, productType);
        }
        AjaxResult result = new AjaxResult();
        result.put("data", productInfoList);
        return result;
    }
    /**
     * 降水短临预警回执(山洪 or 地灾)
     */
    @Override
    public AjaxResult getRainDisaster(String productId, String type) {
        List<RainDisaster> rainDisasterList = disasterWarningMapper.selectRainDisaster(productId, type);
        Long success = disasterWarningMapper.selectRainDisasterSuccess(productId, type);
        Long total = disasterWarningMapper.selectRainDisasterTotal(productId, type);
        AjaxResult result = new AjaxResult();
        result.put("successTotal", success);
        result.put("total", total);
        result.put("data", rainDisasterList);
        return result;
    }
}
