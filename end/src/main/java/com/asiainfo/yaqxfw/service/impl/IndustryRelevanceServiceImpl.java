package com.asiainfo.yaqxfw.service.impl;

import com.asiainfo.yaqxfw.entity.IndustryRelevance;
import com.asiainfo.yaqxfw.entity.RainLive;
import com.asiainfo.yaqxfw.entity.TelPermission;
import com.asiainfo.yaqxfw.entity.TemperatureLive;
import com.asiainfo.yaqxfw.mapper.IndustryRelevanceMapper;
import com.asiainfo.yaqxfw.service.IIndustryRelevanceService;
import com.asiainfo.yaqxfw.service.ITelPermissionService;
import com.asiainfo.yaqxfw.util.AjaxResult;
import com.asiainfo.yaqxfw.util.StringUtils;
import com.asiainfo.yaqxfw.util.TokenProvider;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * 行业配置 服务实现类
 * </p>
 *
 * @author kms
 * @since 2022-09-09
 */
@Service
public class IndustryRelevanceServiceImpl extends ServiceImpl<IndustryRelevanceMapper, IndustryRelevance> implements IIndustryRelevanceService {

    @Autowired
    private IndustryRelevanceMapper industryRelevanceMapper;

    @Autowired
    private ITelPermissionService iTelPermissionService;

    @Autowired
    private TokenProvider tokenProvider;


    @Override
    public List<IndustryRelevance> listAll(String industryName, boolean containsNoTables) {
        QueryWrapper<IndustryRelevance> queryWrapper = new QueryWrapper<IndustryRelevance>();
        if (StringUtils.isNotBlank(industryName)) {
            queryWrapper.eq("industry_name", industryName);
        }
        if (!containsNoTables) {
            queryWrapper.isNotNull("relevance_table");
        }
        queryWrapper.orderByAsc("id");
        List<IndustryRelevance> industryRelevances = industryRelevanceMapper.selectList(queryWrapper);
        //根据用户权限过滤栏目
        String tel = tokenProvider.getLoginUser().getUserId();
        List<TelPermission> telPermissions = iTelPermissionService.getPermissions(tel);
        return industryRelevances.stream().filter(industryRelevance ->
                ConfigServiceImpl.containsPermission(telPermissions, industryRelevance.getIndustryName())).collect(Collectors.toList());
    }

    @Override
    public AjaxResult getIndustryRainDetail(String industryName) {
        //根据industryName查询出配置的数据表
        List<IndustryRelevance> industryRelevances = listAll(industryName, false);
        if (industryRelevances == null || industryRelevances.size() <= 0) {
            return AjaxResult.error("无查证数据权限");
        }
        IndustryRelevance industryRelevance = industryRelevances.get(0);
        List<RainLive> rainLives = industryRelevanceMapper.getIndustryRainDetail(industryRelevance.getRelevanceTable(), industryRelevance.getConditon());
        AjaxResult returnAjaxResult = AjaxResult.success();
        if (rainLives != null && rainLives.size() > 0) {
            returnAjaxResult.put("collectTime", rainLives.get(0).getTime());
        }
        return returnAjaxResult.put("data", rainLives);
    }

    @Override
    public AjaxResult getIndustryTemperatureDetail(String industryName) {
        //根据industryName查询出配置的数据表
        List<IndustryRelevance> industryRelevances = listAll(industryName, false);
        if (industryRelevances == null || industryRelevances.size() <= 0) {
            return AjaxResult.error("无查证数据权限");
        }
        IndustryRelevance industryRelevance = industryRelevances.get(0);
        List<TemperatureLive> temperatureLives = industryRelevanceMapper.getIndustryTemperatureDetail(industryRelevance.getRelevanceTable(), industryRelevance.getConditon());
        AjaxResult returnAjaxResult = AjaxResult.success();
        if (temperatureLives != null && temperatureLives.size() > 0) {
            returnAjaxResult.put("collectTime", temperatureLives.get(0).getTime());
        }
        return returnAjaxResult.put("data", temperatureLives);
    }
}
