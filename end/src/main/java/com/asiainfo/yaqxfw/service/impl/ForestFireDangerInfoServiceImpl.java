package com.asiainfo.yaqxfw.service.impl;

import com.asiainfo.yaqxfw.constants.Constants;
import com.asiainfo.yaqxfw.entity.ForestFireDangerInfo;
import com.asiainfo.yaqxfw.entity.ProductInfo;
import com.asiainfo.yaqxfw.entity.ProductInfoNew;
import com.asiainfo.yaqxfw.mapper.ForestFireDangerInfoMapper;
import com.asiainfo.yaqxfw.mapper.ProductInfoMapper;
import com.asiainfo.yaqxfw.service.IForestFireDangerInfoService;
import com.asiainfo.yaqxfw.util.AjaxResult;
import com.asiainfo.yaqxfw.util.DateUtils;
import com.asiainfo.yaqxfw.util.TokenProvider;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author kms
 * @since 2023-05-08
 */
@Service
public class ForestFireDangerInfoServiceImpl extends ServiceImpl<ForestFireDangerInfoMapper, ForestFireDangerInfo> implements IForestFireDangerInfoService {

    @Autowired
    private ForestFireDangerInfoMapper forestFireDangerInfoMapper;

    @Autowired
    private ProductInfoMapper productInfoMapper;

    @Autowired
    private TokenProvider tokenProvider;

    @Override
    public AjaxResult queryCounty() {
        String curCounty = tokenProvider.getWebUser().getCounty().trim();
        if(curCounty.indexOf(Constants.COUNTY_ALL) >= 0){
            return AjaxResult.success().put("data", forestFireDangerInfoMapper.queryCounty(Constants.COUNTY_ALL));
        }else{
            if (curCounty.indexOf("区") > 0) {
                curCounty = curCounty.substring(0, curCounty.indexOf("区"));
            } else if (curCounty.indexOf("县") > 0) {
                curCounty = curCounty.substring(0, curCounty.indexOf("县"));
            }
            List<String> countyList = new ArrayList<>();
            countyList.add(curCounty);
            return AjaxResult.success().put("data", countyList);
        }
    }

    @Override
    public AjaxResult queryRiskyArea(String county) {
        if(StringUtils.isNotBlank(county)){
            county = county.trim();
        }
        //选择雅安时查询出全部, 将county置为空
        if(StringUtils.isNotBlank(county) && county.indexOf(Constants.COUNTY_ALL) >= 0){
            county = "";
        }
        return AjaxResult.success().put("data", forestFireDangerInfoMapper.queryRiskyArea(county));
    }

    @Override
    public AjaxResult generateWarn(ProductInfoNew productInfo) {
        // 参数校验
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(productInfo.checkProductTimeStr())
                .append(productInfo.checkProductUnit())
                .append(productInfo.checkProductClass())
                .append(productInfo.checkProductNumber())
                .append(productInfo.checkProductArea())
                .append(productInfo.checkProductVillage())
                .append(productInfo.checkProductContent());
        // 参数不合法
        if (StringUtils.isNotEmpty(stringBuilder.toString())) {
            return AjaxResult.error(stringBuilder.toString());
        }
        String productId = UUID.randomUUID().toString().replaceAll("-", "").substring(0, 15);
        QueryWrapper<ProductInfo> wrapper = new QueryWrapper<>();
        wrapper.eq("product_id", productId);
        if (productInfoMapper.exists(wrapper)) {
            //重新生成
            productId = UUID.randomUUID().toString().replaceAll("-", "").substring(0, 15);
        }
        productInfo.setProductId(productId);
        productInfo.setProductVillage(productInfo.getProductVillage().replaceAll(",",";"));
        productInfo.setItt(new Date());
        productInfo.setMark(Constants.FOREST_FIRE_WARN_MARK);
        productInfo.setProductTime(DateUtils.minuteStrToDate(productInfo.getProductTimeStr()));
        return forestFireDangerInfoMapper.generateWarn(productInfo) != Constants.OPERATION_FAIL ? AjaxResult.success().put("data", Constants.SUCCESS): AjaxResult.error("数据入库失败，请检查后台");
    }


}
