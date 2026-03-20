package com.asiainfo.yaqxfw.service.iot.impl;

import cn.hutool.core.util.StrUtil;
import com.asiainfo.yaqxfw.Exception.iot.MyRuntimeException;
import com.asiainfo.yaqxfw.entity.iot.*;
import com.asiainfo.yaqxfw.mapper.DisasterPointInfoMapper;
import com.asiainfo.yaqxfw.mapper.LogSmsMapper;
import com.asiainfo.yaqxfw.mapper.TelephoneMapper;
import com.asiainfo.yaqxfw.service.iot.PreciseTargetingService;
import com.asiainfo.yaqxfw.util.TokenProvider;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * @author Shi
 * @version 1.0
 * @description: 精准靶向服务
 * @date 2024/7/6 17:58
 */
@Service
public class PreciseTargetingServiceImpl implements PreciseTargetingService {


    @Autowired
    private DisasterPointInfoMapper disasterPointInfoMapper;
    @Autowired
    private TelephoneMapper telephoneMapper;
    @Autowired
    private LogSmsMapper logSmsMapper;
    @Autowired
    private TokenProvider tokenProvider;

    /**
     * @param county 区
     * @param town   镇
     * @param type   灾害类型
     * @return
     */
    @Override
    public PageResult rainOfGeologyList(String county, String town, String type,String diseaterClass, PageQuery pageQuery,Boolean isTravel) {
        //判断是否为市级单位，非市级只能查询本区县信息
        if(isTravel == null){
            throw new MyRuntimeException("请选择是否为旅游景点！", 500);
        }
//        Map<String, String> map = tokenProvider.queryRoleByCountyAndTown(county, town);
//        county = map.get("county");
//        town = map.get("town");
        PageHelper.startPage(pageQuery.getPageNum(), pageQuery.getPageSize());
        List<RainCapacity> rainCapacityList =
                disasterPointInfoMapper.selectRainLiveAndForestList(county, town, type,diseaterClass,isTravel);
        return getPageResult(rainCapacityList);
    }


    /**
     * @param disasterId
     * @return
     */
    @Override
    public List<HazardContact> HazardContactList(String disasterId,String type) {
        if (StrUtil.isBlank(disasterId)) {
            throw new RuntimeException("灾害编号不能为空！");
        }
        return telephoneMapper.selectHazardContactList(disasterId,type);
    }

    @Override
    public PageResult selectRainfallWarningStatistics(QueryStatisticsDto queryStatisticsDto) {
        String begin = queryStatisticsDto.getBegin();
        String end = queryStatisticsDto.getEnd();
        String county = queryStatisticsDto.getCounty();
        if (begin == null || end == null) {
            throw new MyRuntimeException("请输入筛选时间！",500);
        }
        String diseaterClass = queryStatisticsDto.getDiseaterClass();
        if (StrUtil.isBlank(diseaterClass)) {
            throw new MyRuntimeException("请输入灾害类型！",500);
        }
        PageQuery pageQuery = queryStatisticsDto.getPageQuery();
        PageHelper.startPage(pageQuery.getPageNum(), pageQuery.getPageSize());
        List<RainfallWarningStatistics> list =
                logSmsMapper.selectRainfallWarningStatistics(begin, end,
                        county, queryStatisticsDto.getType(),diseaterClass);
        return getPageResult(list);
    }

    private PageResult getPageResult(List list) {
        PageInfo info = new PageInfo<>(list);
        return new PageResult(info.getTotal(), info.getPages(), info.getList());
    }
}
