package com.asiainfo.yaqxfw.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.asiainfo.yaqxfw.entity.*;
import com.asiainfo.yaqxfw.mapper.ProductInfoMapper;
import com.asiainfo.yaqxfw.service.ICalloutService;
import com.asiainfo.yaqxfw.service.IConfigService;
import com.asiainfo.yaqxfw.service.IProductInfoService;
import com.asiainfo.yaqxfw.util.AjaxResult;
import com.asiainfo.yaqxfw.util.DateUtils;
import com.asiainfo.yaqxfw.util.StringUtils;
import com.asiainfo.yaqxfw.util.TokenProvider;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 *
 * @author hjg
 * @since 2024-07-07
 */
@Service
public class ProductInfoServiceImpl extends ServiceImpl<ProductInfoMapper, ProductInfo> implements IProductInfoService {

    @Autowired
    private ProductInfoMapper productInfoMapper;

    @Autowired
    private IConfigService iConfigService;

    @Autowired
    private ICalloutService iCalloutService;

    @Autowired
    private TokenProvider tokenProvider;


    @Override
    public AjaxResult getList(String type, String countyName, String beginTime, String endTime) {
        QueryWrapper<ProductInfo> queryWrapper = new QueryWrapper<ProductInfo>();
        queryWrapper.like("product_type", type);
        if (StringUtils.isNotBlank(countyName)) {
            if ("经开".equals(countyName)) {
                queryWrapper.like("product_area", "名山");
            } else {
                queryWrapper.like("product_area", countyName);
            }
        }
        queryWrapper.ge("product_time", DateUtils.getDate(beginTime + " 00:00:00"));
        queryWrapper.le("product_time", DateUtils.getDate(endTime + " 23:59:59"));
        queryWrapper.orderByDesc("product_time");
        return AjaxResult.success().put("data", productInfoMapper.selectList(queryWrapper));
    }


    @Override
    public AjaxResult getInfo(String productId, String county, String town, String telType, String confirmed, String name, String tel) {
        if ("地灾降水短临".equals(telType)) {
            telType = "地质灾害";
        }
        if ("山洪降水短临".equals(telType)) {
            telType = "山洪灾害";
        }
        if ("地灾暴雨预警".equals(telType)) {
            telType = "地质灾害";
        }
        if ("山洪暴雨预警".equals(telType)) {
            telType = "山洪灾害";
        }
        List<LogProduct24h> infos = productInfoMapper.getInfo(productId, county, town, telType, confirmed, name, tel);
        String manalCallMin = iConfigService.getSingleConfig("manalCallMin").getCode();
        String manalCallMax = iConfigService.getSingleConfig("manalCallMax").getCode();
        //判断用户是否为管理员角色，如果不是，不能进行人工外呼
        LoginUser loginUser = tokenProvider.getLoginUser();
        boolean isAdmin = loginUser.adminRole();
        int[] totalNumber = {0, 0};
        infos.forEach(info -> {
            totalNumber[0] = totalNumber[0] + 1; // 回执总数
            if (info.getConfirmTime() == null) {
                Date now = new Date();
                Date sendTime = info.getSmsSendTime();
                Date manalCallMinTime = DateUtils.getDateAfterMinute(sendTime, Integer.parseInt(manalCallMin));
                Date manalCallMaxTime = DateUtils.getDateAfterMinute(sendTime, Integer.parseInt(manalCallMax));
                if (now.after(manalCallMinTime) && now.before(manalCallMaxTime) && isAdmin) {
                    info.setCanCall(true);
                }
            } else {
                totalNumber[1] = totalNumber[1] + 1; // 已回执
            }
        });
        return AjaxResult.success().put("data", infos).put("totalNumber", totalNumber[0]).put("confirmedNumber", totalNumber[1]);
    }


    @Override
    public AjaxResult getRate(String telType, String sourceCountyName, String townName, String beginTime, String endTime) {
        String productType = telType;
        Integer rainforcastConfirm = null; //为1表示降水短临
        Integer productConfirm = null; // 为1表示暴雨预警
        // 判断productType的类型
        if (productType.indexOf("降水短临") >= 0) {
            productType = "降水短临";
            rainforcastConfirm = 1;
        }
        if (productType.indexOf("暴雨预警") >= 0) {
            productType = "暴雨预警";
            productConfirm = 1;
        }
        // 判断需要查询的telephone对应type的类型
        if("地灾暴雨预警".equals(telType)){
            telType = "地质灾害";
        } else if("山洪暴雨预警".equals(telType)){
            telType = "山洪灾害";
        } else if("地灾降水短临".equals(telType)) {
            telType = "地质灾害";
        }else if("山洪降水短临".equals(telType)){
            telType = "山洪灾害";
        }else if("文旅预警".equals(productType)) {
            telType = "文旅场所";
        }

        String countyName = sourceCountyName;
        if ("经开".equals(sourceCountyName)) {
            countyName = "名山";
        }
        List<JSONObject> returnJSON = new ArrayList<JSONObject>();
        if (StringUtils.isBlank(countyName)) {// 查询全部
            returnJSON = productInfoMapper.getRate(productType, telType, rainforcastConfirm, productConfirm, countyName, beginTime, endTime, null);
        } else if (StringUtils.isBlank(townName)) { // 如果townName为空，查询区县
            //统计县级数据
            List<JSONObject> rate = new ArrayList<JSONObject>();
            //成员单位数据
            List<JSONObject> rateCydw = new ArrayList<JSONObject>();
            if ("经开".equals(sourceCountyName)) {//如果查询经开，不统计县级数据
                rate = productInfoMapper.getRate(productType, telType, rainforcastConfirm, productConfirm, countyName, beginTime, endTime, "经开");
            } else if ("名山".equals(sourceCountyName)) {
                rate = productInfoMapper.getRate(productType, telType, rainforcastConfirm, productConfirm, countyName, beginTime, endTime, "名山");
            } else {//非经开，统计县级数据
                rate = productInfoMapper.getRate(productType, telType, rainforcastConfirm, productConfirm, countyName, beginTime, endTime, null);
            }
            if ("经开".equals(sourceCountyName)) {
                rateCydw = productInfoMapper.getRateCydw(productType, telType, rainforcastConfirm, productConfirm, countyName, "经开", beginTime, endTime);
            } else {//非经开，统计县级数据
                rateCydw = productInfoMapper.getRateCydw(productType, telType, rainforcastConfirm, productConfirm, countyName, null, beginTime, endTime);
            }
            //雅安是按区县分组，还需要单独处理
            List<JSONObject> rateGroupByCity = new ArrayList<JSONObject>();
            if (countyName.indexOf("雅安") >= 0) {
                rateGroupByCity = productInfoMapper.getRateGroupByCity(productType, telType, rainforcastConfirm, productConfirm, countyName, beginTime, endTime);
            }
            //查询所有镇一级数据
            List<JSONObject> rateGroupByTown = new ArrayList<JSONObject>();
            if ("经开".equals(sourceCountyName)) {
                rateGroupByTown = productInfoMapper.getRateGroupByTown(productType, telType, rainforcastConfirm, productConfirm, countyName, "永兴街道", beginTime, endTime);
            } else {//非经开，统计县级数据
                rateGroupByTown = productInfoMapper.getRateGroupByTown(productType, telType, rainforcastConfirm, productConfirm, countyName, townName, beginTime, endTime);
            }
            JSONObject thisRate = null;
            for (int i = 0; i < rate.size(); i++) {
                thisRate = rate.get(i);
                if (!"经开".equals(sourceCountyName)) {
                    returnJSON.add(thisRate);
                }

                JSONObject thisRateCydw = null;
                JSONObject thisRateGroupByCity = null;
                JSONObject thisRateGroupByTown = null;
                List<JSONObject> suitableRateCydw = new ArrayList<JSONObject>();
                List<JSONObject> suitableRateGroupByCity = new ArrayList<JSONObject>();
                List<JSONObject> suitableRateGroupByTown = new ArrayList<JSONObject>();
                for (int j = 0; j < rateCydw.size(); j++) {
                    thisRateCydw = rateCydw.get(j);
                    if (((String) thisRate.get("product_time")).equals((String) thisRateCydw.get("product_time"))
                            && ((String) thisRate.get("product_area")).equals((String) thisRateCydw.get("product_area"))) {
                        thisRateCydw.put("town", "成员单位");
                        suitableRateCydw.add(thisRateCydw);
                    }
                }
                if (rateGroupByCity != null) {
                    for (int j = 0; j < rateGroupByCity.size(); j++) {
                        thisRateGroupByCity = rateGroupByCity.get(j);
                        if (((String) thisRate.get("product_time")).equals((String) thisRateGroupByCity.get("product_time"))
                                && ((String) thisRate.get("product_area")).equals((String) thisRateGroupByCity.get("product_area"))) {
                            suitableRateGroupByCity.add(thisRateGroupByCity);
                        }
                    }
                }
                for (int j = 0; j < rateGroupByTown.size(); j++) {
                    thisRateGroupByTown = rateGroupByTown.get(j);
                    if (((String) thisRate.get("product_time")).equals((String) thisRateGroupByTown.get("product_time"))
                            && ((String) thisRate.get("product_area")).equals((String) thisRateGroupByTown.get("product_area"))) {
                        suitableRateGroupByTown.add(thisRateGroupByTown);
                    }
                }
                returnJSON.addAll(suitableRateCydw);
                try {
                    tokenProvider.getWebUser();
                    returnJSON.addAll(suitableRateGroupByCity);
                    returnJSON.addAll(suitableRateGroupByTown);
                } catch (NullPointerException e) {
                    e.printStackTrace();
                }

            }
        } else { // 查询乡镇
            returnJSON = productInfoMapper.getRateGroupByTown(productType, telType, rainforcastConfirm, productConfirm, countyName, townName, beginTime, endTime);
        }
        return AjaxResult.success().put("data", returnJSON);
    }


    @Override
    public AjaxResult getRateHMS(String telType, String sourceCountyName, String townName, String beginTime, String endTime) {
        String productType = telType;
        Integer rainforcastConfirm = null; //为1表示降水短临
        Integer productConfirm = null; // 为1表示暴雨预警
        // 判断productType的类型
        if (productType.indexOf("降水短临") >= 0) {
            productType = "降水短临";
            rainforcastConfirm = 1;
        }
        if (productType.indexOf("暴雨预警") >= 0) {
            productType = "暴雨预警";
            productConfirm = 1;
        }
        // 判断需要查询的telephone对应type的类型
        if("地灾暴雨预警".equals(telType)){
            telType = "地质灾害";
        } else if("山洪暴雨预警".equals(telType)){
            telType = "山洪灾害";
        } else if("地灾降水短临".equals(telType)) {
            telType = "地质灾害";
        }else if("山洪降水短临".equals(telType)){
            telType = "山洪灾害";
        }

        String countyName = sourceCountyName;
        if ("经开".equals(sourceCountyName)) {
            countyName = "名山";
        }
        List<JSONObject> returnJSON = new ArrayList<JSONObject>();
        if (StringUtils.isBlank(countyName)) {// 查询全部
            returnJSON = productInfoMapper.getRateHMS(productType, telType, rainforcastConfirm, productConfirm, countyName, beginTime, endTime, null);
        } else if (StringUtils.isBlank(townName)) { // 如果townName为空，查询区县
            //统计县级数据
            List<JSONObject> rate = new ArrayList<JSONObject>();
            //成员单位数据
            List<JSONObject> rateCydw = new ArrayList<JSONObject>();
            if ("经开".equals(sourceCountyName)) {//如果查询经开，不统计县级数据
                rate = productInfoMapper.getRateHMS(productType, telType, rainforcastConfirm, productConfirm, countyName, beginTime, endTime, "经开");
            } else if ("名山".equals(sourceCountyName)) {
                rate = productInfoMapper.getRateHMS(productType, telType, rainforcastConfirm, productConfirm, countyName, beginTime, endTime, "名山");
            } else {//非经开，统计县级数据
                rate = productInfoMapper.getRateHMS(productType, telType, rainforcastConfirm, productConfirm, countyName, beginTime, endTime, null);
            }
            if ("经开".equals(sourceCountyName)) {
                rateCydw = productInfoMapper.getRateCydwHMS(productType, telType, rainforcastConfirm, productConfirm, countyName, "经开", beginTime, endTime);
            } else {//非经开，统计县级数据
                rateCydw = productInfoMapper.getRateCydwHMS(productType, telType, rainforcastConfirm, productConfirm, countyName, null, beginTime, endTime);
            }
            //雅安是按区县分组，还需要单独处理
            List<JSONObject> rateGroupByCity = new ArrayList<JSONObject>();
            if (countyName.indexOf("雅安") >= 0) {
                rateGroupByCity = productInfoMapper.getRateGroupByCityHMS(productType, telType, rainforcastConfirm, productConfirm, countyName, beginTime, endTime);
            }
            //查询所有镇一级数据
            List<JSONObject> rateGroupByTown = new ArrayList<JSONObject>();
            if ("经开".equals(sourceCountyName)) {
                rateGroupByTown = productInfoMapper.getRateGroupByTownHMS(productType, telType, rainforcastConfirm, productConfirm, countyName, "永兴街道", beginTime, endTime);
            } else {//非经开，统计县级数据
                rateGroupByTown = productInfoMapper.getRateGroupByTownHMS(productType, telType, rainforcastConfirm, productConfirm, countyName, townName, beginTime, endTime);
            }
            JSONObject thisRate = null;
            for (int i = 0; i < rate.size(); i++) {
                thisRate = rate.get(i);
                if (!"经开".equals(sourceCountyName)) {
                    returnJSON.add(thisRate);
                }

                JSONObject thisRateCydw = null;
                JSONObject thisRateGroupByCity = null;
                JSONObject thisRateGroupByTown = null;
                List<JSONObject> suitableRateCydw = new ArrayList<JSONObject>();
                List<JSONObject> suitableRateGroupByCity = new ArrayList<JSONObject>();
                List<JSONObject> suitableRateGroupByTown = new ArrayList<JSONObject>();
                for (int j = 0; j < rateCydw.size(); j++) {
                    thisRateCydw = rateCydw.get(j);
                    if (((String) thisRate.get("product_time")).equals((String) thisRateCydw.get("product_time"))
                            && ((String) thisRate.get("product_area")).equals((String) thisRateCydw.get("product_area"))) {
                        thisRateCydw.put("town", "成员单位");
                        suitableRateCydw.add(thisRateCydw);
                    }
                }
                if (rateGroupByCity != null) {
                    for (int j = 0; j < rateGroupByCity.size(); j++) {
                        thisRateGroupByCity = rateGroupByCity.get(j);
                        if (((String) thisRate.get("product_time")).equals((String) thisRateGroupByCity.get("product_time"))
                                && ((String) thisRate.get("product_area")).equals((String) thisRateGroupByCity.get("product_area"))) {
                            suitableRateGroupByCity.add(thisRateGroupByCity);
                        }
                    }
                }
                for (int j = 0; j < rateGroupByTown.size(); j++) {
                    thisRateGroupByTown = rateGroupByTown.get(j);
                    if (((String) thisRate.get("product_time")).equals((String) thisRateGroupByTown.get("product_time"))
                            && ((String) thisRate.get("product_area")).equals((String) thisRateGroupByTown.get("product_area"))) {
                        suitableRateGroupByTown.add(thisRateGroupByTown);
                    }
                }
                returnJSON.addAll(suitableRateCydw);
                returnJSON.addAll(suitableRateGroupByCity);
                returnJSON.addAll(suitableRateGroupByTown);
            }
        } else { // 查询乡镇
            returnJSON = productInfoMapper.getRateGroupByTownHMS(productType, telType, rainforcastConfirm, productConfirm, countyName, townName, beginTime, endTime);
        }
        return AjaxResult.success().put("data", returnJSON);
    }

    @Override
    public String callOut(String tel, String name, String productId) {
        String fcId = "";
        try {
            fcId = iCalloutService.createOrGetSpeechCraft(productId);
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (StringUtils.isBlank(fcId)) {
            return "获取话术失败";
        }
        CalloutUser calloutUser = new CalloutUser(tel, name);
        List<CalloutUser> list = new ArrayList<CalloutUser>();
        list.add(calloutUser);
        Map<String, Object> result = new HashMap<String, Object>();
        try {
            result = iCalloutService.callUserList(fcId, list);
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (result != null) {
            return (String) result.get("rtnMsg");
        } else {
            return "调外呼接口失败";
        }
    }
}
