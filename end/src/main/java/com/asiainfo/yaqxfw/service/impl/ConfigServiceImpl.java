package com.asiainfo.yaqxfw.service.impl;

import com.asiainfo.yaqxfw.entity.ALLConfig;
import com.asiainfo.yaqxfw.entity.Config;
import com.asiainfo.yaqxfw.entity.LoginUser;
import com.asiainfo.yaqxfw.entity.TelPermission;
import com.asiainfo.yaqxfw.mapper.ConfigMapper;
import com.asiainfo.yaqxfw.service.IAlarmListService;
import com.asiainfo.yaqxfw.service.IConfigService;
import com.asiainfo.yaqxfw.service.IMeteorologicalListService;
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
 * 地市编码 服务实现类
 * </p>
 *
 * @author kms
 * @since 2022-08-29
 */
@Service
public class ConfigServiceImpl extends ServiceImpl<ConfigMapper, Config> implements IConfigService {

    @Autowired
    private ConfigMapper configMapper;

    @Autowired
    private TokenProvider tokenProvider;

    @Autowired
    private ITelPermissionService iTelPermissionService;


    @Autowired
    private IAlarmListService iAlarmListService;

    @Autowired
    private IMeteorologicalListService iMeteorologicalListService;

    @Override
    public List<ALLConfig> getAllConfigExtendAlarm() {
        return configMapper.getAllConfigExtendAlarm();
    }


    @Override
    public List<ALLConfig> getAllAlarmConfig() {
        return configMapper.getAllAlarmConfig();
    }


    @Override
    public List<Config> listColumns(String fileType) {
        QueryWrapper<Config> configQueryWrapper = new QueryWrapper<>();
        configQueryWrapper.eq("type", fileType);
        configQueryWrapper.orderByAsc("id");
        List<Config> configs = configMapper.selectList(configQueryWrapper);
        //根据用户权限过滤栏目
        LoginUser loginUser = tokenProvider.getLoginUser();
        List<TelPermission> telPermissions = iTelPermissionService.getPermissions(loginUser.getUserId());
        List<Config> filterList = configs.stream().filter(
                config -> {
                    if (StringUtils.isNotBlank(config.getIndustryName())) {
                        return containsPermission(telPermissions, config.getIndustryName());
                    } else {
                        return true;
                    }
                }
        ).collect(Collectors.toList());
        //按不同类型检查生成了多少个预警
        filterList.forEach(config -> {
            searchAlarmNum(config, loginUser);
        });
        return filterList;
    }

    public void searchAlarmNum(Config config, LoginUser loginUser) {
        //预警信号：过去24小时
        //地质灾害气象风险预警：过去24小时
        //山洪灾害气象风险预警：过去24小时
        String county = loginUser.getCounty();
        //雅安用户默认查询全部数据
        /*if ("雅安".equals(loginUser.getCounty())) {
            county = "";
        }*/
        //if (config.isWarn() || config.isSHZHAlarm() || config.isDZZHAlarm()) {
        if (config.isAlarmList()) {
            AjaxResult result = null;
            //按行业权限查询时，不按具体的县
            if (config.searchWithIndustry()) {
                result = iAlarmListService.getList(config.getName(), null, null, null, 365);
            } else {
                result = iAlarmListService.getList(config.getName(), county, null, null, 365);
            }
            if (result.isSuccess()) {
                config.setAlarmNum((int) result.get("numIn24Hours"));
            }
        }

        if (config.isMeteorologicalList()) {
            AjaxResult result = null;
            //按行业权限查询时，不按具体的县
            if (config.searchWithIndustry()) {
                result = iMeteorologicalListService.getList(config.getName(), null, null, null, 365 * 12);
            } else {
                result = iMeteorologicalListService.getList(config.getName(), county, null, null, 365 * 12);
            }
            if (result.isSuccess()) {
                config.setAlarmNum((int) result.get("numIn24Hours"));
            }
        }

        /*//预警：72小时
        if (config.isAlarm()) {
            AjaxResult result = null;
            if (config.searchWithIndustry()) {
                result = iAlarmListService.getList(config.getName(), null, 3);
            } else {
                result = iAlarmListService.getList(config.getName(), county, 3);
            }
            if (result.isSuccess()) {
                config.setAlarmNum((int) result.get("size"));
            }
            return;
        }*/

        //灾害性短临天气预报：支持过去12小时最新产品的状态提醒
        /*if (config.isZHDLPreBoard()) {
            AjaxResult result = null;
            //这里的12是小时
            if (config.searchWithIndustry()) {
                result = iMeteorologicalListService.getList(config.getName(), null, 12);
            } else {
                result = iMeteorologicalListService.getList(config.getName(), county, 12);
            }
            if (result.isSuccess()) {
                config.setAlarmNum((int) result.get("size"));
            }
            return;
        }*/

        /*//其它的都是服务产品，支持过去24小时最新产品的状态提醒
        AjaxResult result = null;
        if (config.searchWithIndustry()) {
            result = iMeteorologicalListService.getList(config.getName(), null, 24);
        } else {
            result = iMeteorologicalListService.getList(config.getName(), county, 24);
        }
        //这里的24是小时
        if (result.isSuccess()) {
            config.setAlarmNum((int) result.get("size"));
        }*/
    }

    public static boolean containsPermission(List<TelPermission> telPermissions, String name) {
        for (TelPermission telPermission : telPermissions) {
            if (name.contains(telPermission.getPermission())) {
                return true;
            }
        }
        return false;
    }


    @Override
    public Config getSingleConfig(String type) {
        QueryWrapper<Config> configQueryWrapper = new QueryWrapper<>();
        configQueryWrapper.eq("type", type);
        configQueryWrapper.orderByDesc("id");
        List<Config> configs = configMapper.selectList(configQueryWrapper);
        if (configs != null && configs.size() > 0) {
            return configs.get(0);
        }
        return null;
    }
}
