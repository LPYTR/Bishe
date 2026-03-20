package com.asiainfo.yaqxfw.service.impl;

import com.asiainfo.yaqxfw.entity.Town;
import com.asiainfo.yaqxfw.mapper.TownMapper;
import com.asiainfo.yaqxfw.service.ITownService;
import com.asiainfo.yaqxfw.util.AjaxResult;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.poi.ss.formula.functions.T;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author LinPeng
 * @since 2022-08-12
 */
@Service
public class TownServiceImpl extends ServiceImpl<TownMapper, Town> implements ITownService {
    @Autowired
    private TownMapper townMapper;

    /**
     * 查询所有的县镇乡
     *
     * @return
     */
    @Override
    public AjaxResult selectAll() {
        List<Town> zoneObjs = townMapper.selectList(null);
        for (Town zoneObj : zoneObjs) {
            String county = zoneObj.getCounty();
            if(county.indexOf("区")>=0||county.indexOf("县")>=0){
                zoneObj.setCounty(county.substring(0,county.length()-1));
            }
        }
        zoneObjs.add(new Town("雅安","雅安","雅安"));
        // zoneObjs.add(new Town("达州","达州","达州"));
        return AjaxResult.success().put("data",zoneObjs);
    }

    /**
     *  根据用户权限，查询其所有能操作的county
     * @param county
     * @return
     */
    @Override
    public AjaxResult selectCounty(String county) {
        QueryWrapper<Town> queryWrapper = new QueryWrapper<Town>();
        if (!county.contains("雅安")) {
            queryWrapper.eq("county", county);
        }
        return AjaxResult.success().put("data", townMapper.selectList(queryWrapper));
    }


    @Override
    public AjaxResult selectAllCounty() {
        List<String> counties = townMapper.getProductZone();
        for (int i = 0; i < counties.size(); i++) {
            String county = counties.get(i);
            if (county.length() >= 2) {
                counties.set(i, county.substring(0, 2));
            }
        }
        return AjaxResult.success().put("data", counties);
    }

    @Override
    public AjaxResult selectTownsByCounty(String county) {
        QueryWrapper<Town> queryWrapper = new QueryWrapper<Town>();
        queryWrapper.like("county", county);
        queryWrapper.orderByAsc("county");
        return AjaxResult.success().put("data", townMapper.selectTownsByCounty(county));
    }
}
