package com.asiainfo.yaqxfw.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.asiainfo.yaqxfw.entity.*;
import com.asiainfo.yaqxfw.enums.DefaultStation;
import com.asiainfo.yaqxfw.mapper.RainLiveMapper;
import com.asiainfo.yaqxfw.service.*;
import com.asiainfo.yaqxfw.util.*;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * <p>
 * 专业专项的栏目 服务实现类
 * </p>
 *
 * @author kms
 * @since 2022-08-26
 */
@Service
public class RainLiveServiceImpl extends ServiceImpl<RainLiveMapper, RainLive> implements IRainLiveService {

    @Autowired
    private RainLiveMapper rainLiveMapper;

    @Autowired
    private IWindLiveService iWindLiveService;


    @Autowired
    private ITemperatureLiveService iTemperatureLiveService;


    @Autowired
    private IHumidityLiveService iHumidityLiveService;

    @Autowired
    private IAlarmListService iAlarmListService;

    @Autowired
    private TokenProvider tokenProvider;
    @Override
    public AjaxResult getDetail(String county, String town) {
        QueryWrapper<RainLive> queryWrapper = new QueryWrapper<RainLive>();
        //增加规则1，超过6小时未更新的数据不显示
        //queryWrapper.apply("update_time>GETDATE()-0.25");
        //增加规则2，超过1小时未更新的数据不显示
        queryWrapper.apply("update_time BETWEEN DATEADD(HOUR, -1, GETDATE()) AND GETDATE()");
        if (StringUtils.isNotBlank(county)) {
            queryWrapper.eq("county", county);
        }
        if (StringUtils.isNotBlank(town)) {
            queryWrapper.eq("town", town);
        }
        queryWrapper.orderByAsc("county").orderByAsc("town");
        List<RainLive> rainLives = rainLiveMapper.selectList(queryWrapper);
        AjaxResult data = AjaxResult.success().put("data", rainLives);
        if (rainLives != null && rainLives.size() > 0) {
            data.put("collectTime", rainLives.get(0).getTime());
        }
        return data;
    }

    public RainLive getRainLive(String county, String sName) {
        QueryWrapper<RainLive> queryWrapper = new QueryWrapper<RainLive>();
        queryWrapper.eq("county", county);
        if (StringUtils.isBlank(sName)) {
            queryWrapper.like("ws_name", county); //eq改为like
        } else {
            queryWrapper.like("ws_name", sName); //eq改为like
        }
        queryWrapper.orderByAsc("county").orderByAsc("town");
        List<RainLive> rainLives = rainLiveMapper.selectList(queryWrapper);
        if (rainLives != null && rainLives.size() > 0) {
            return rainLives.get(0);
        }
        return null;
    }


    @Override
    public AjaxResult getNormalDetail(BigDecimal lon, BigDecimal lat) {
        //返回的参数
        JSONObject jsonObject = new JSONObject();
        //获取日期相关的一些参数
        Date date = new Date();
        jsonObject.put("dateStr", DateUtils.getTime());
        jsonObject.put("weekDay", DateUtils.getChWeekDay(date));
        jsonObject.put("chDateStr", DateUtils.getChDay(date));
        jsonObject.put("chHoliday", DateUtils.getChHoliday(date));
        jsonObject.put("chTerms", DateUtils.getChTerms(date));

        //根据经纬度查询归属
        Location location = MapUtils.getAddressInfoByLonAndLat(String.valueOf(lon), String.valueOf(lat));
        if (location == null) {
            return AjaxResult.error("获取定位失败");
        }
        jsonObject.put("location", location);
        DefaultStation station = null;
        if (location.getCity().indexOf("雅安") < 0) {
            //如果定位不是雅安市，就显示雨城区的信息
            //获取对应的基站信息
            station = DefaultStation.getSuitableDistrict("雨城区");
        } else {
            //获取每个县默认的气象站
            station = DefaultStation.getSuitableDistrict(location.getDistrict());
        }

        System.out.println("station=" + station);
        jsonObject.put("collectStation", station.getDistrict());
        //根据station查询雨量实况
        RainLive rainLive = getRainLive(station.getDistrict(), station.getsName());
        if (rainLive != null) {
            jsonObject.put("rainAmount", rainLive.getRainMinute());
            jsonObject.put("collectTime", rainLive.getTime());
        }

        //查询风速情况
        WindLive windLive = iWindLiveService.getWindLive(station.getDistrict(), station.getsName());
        if (windLive != null) {
            jsonObject.put("windSpeed", windLive.getDqfs());
            jsonObject.put("winDirection", windLive.getDqfx());
        }

        //查询天气情况
        TemperatureLive temperatureLive = iTemperatureLiveService.getTemperatureLive(station.getDistrict(), station.getsName());
        if (temperatureLive != null) {
            jsonObject.put("temperatureLive", temperatureLive.getDqqw());
        }

        //查询温度情况
        HumidityLive humidityLive = iHumidityLiveService.getHumidityLive(station.getDistrict(), station.getsName());
        if (humidityLive != null) {
            jsonObject.put("humidityLive", humidityLive.getDqsd());
        }

        List<AlarmList> alarmList = iAlarmListService.get24HoursAlarm(station.getDistrict());
        jsonObject.put("alarmList", alarmList);

        //查询预警情况
        return AjaxResult.success().put("data", jsonObject);
    }


    @Override
    public AjaxResult getProfessionalDetail(BigDecimal lon, BigDecimal lat) {
        //返回的参数
        JSONObject jsonObject = new JSONObject();
        //获取日期相关的一些参数
        Date date = new Date();
        jsonObject.put("dateStr", DateUtils.getTime());
        jsonObject.put("weekDay", DateUtils.getChWeekDay(date));
        jsonObject.put("chDateStr", DateUtils.getChDay(date));
        jsonObject.put("chHoliday", DateUtils.getChHoliday(date));
        jsonObject.put("chTerms", DateUtils.getChTerms(date));

        //根据经纬度查询归属
        Location location = MapUtils.getAddressInfoByLonAndLat(String.valueOf(lon), String.valueOf(lat));
        if (location == null) {
            return AjaxResult.error("获取定位失败");
        }
        jsonObject.put("location", location);


        Station addressJmz = new Station();

        if (location.getCity().indexOf("雅安") < 0) {
            //如果定位不是雅安市，就显示雨城区的信息
            //获取对应的基站信息
            DefaultStation station = DefaultStation.getSuitableDistrict("雨城区");
            addressJmz.setCounty(station.getDistrict());
            addressJmz.setSname(station.getsName());
            addressJmz.setElementNum(6);
        } else {
            //从address-jmz表中获取距离最近的气象站信息
            addressJmz = rainLiveMapper.getNearestStation(lon, lat).get(0);
        }

        jsonObject.put("collectStation", addressJmz.getSname());


        //根据station查询雨量实况
        //if (addressJmz.containsRain()) {
        RainLive rainLive = getRainLive(addressJmz.getCounty(), addressJmz.getSname());
           /* if (rainLive == null) {
                rainLive = getRainLive(addressJmz.getCounty(), null);
            }*/
        if (rainLive != null) {
            jsonObject.put("rainAmount", rainLive.getRainMinute());
            jsonObject.put("collectTime", rainLive.getTime());
        }
        //}

        //查询天气情况
        //if (addressJmz.containsTemperaturen()) {
        TemperatureLive temperatureLive = iTemperatureLiveService.getTemperatureLive(addressJmz.getCounty(), addressJmz.getSname());
           /* if (temperatureLive == null) {
                temperatureLive = iTemperatureLiveService.getTemperatureLive(addressJmz.getCounty(), null);
            }*/
        if (temperatureLive != null) {
            jsonObject.put("temperatureLive", temperatureLive.getDqqw());
        }
        //}

        //if (addressJmz.containsWind()) {
        //查询风速情况
        WindLive windLive = iWindLiveService.getWindLive(addressJmz.getCounty(), addressJmz.getSname());
            /*if (windLive == null) {
                windLive = iWindLiveService.getWindLive(addressJmz.getCounty(), null);
            }*/
        if (windLive != null) {
            jsonObject.put("windSpeed", windLive.getDqfs());
            jsonObject.put("winDirection", windLive.getDqfx());
        }
        //}

        //if (addressJmz.containsHumidity()) {
        //查询温度情况
        HumidityLive humidityLive = iHumidityLiveService.getHumidityLive(addressJmz.getCounty(), addressJmz.getSname());
           /* if (humidityLive == null) {
                humidityLive = iHumidityLiveService.getHumidityLive(addressJmz.getCounty(), null);
            }*/
        if (humidityLive != null) {
            jsonObject.put("humidityLive", humidityLive.getDqsd());
        }
        //}

        LoginUser loginUser = tokenProvider.getLoginUser();
        List<AlarmList> alarmList = null;
        if (loginUser != null && loginUser.isWhetherProfessionalUser()) {
            alarmList = iAlarmListService.get24HoursAlarm(loginUser.getCounty());
        } else {
            alarmList = iAlarmListService.get24HoursAlarm("雅安");
        }
        jsonObject.put("alarmList", alarmList);

        //查询预警情况
        return AjaxResult.success().put("data", jsonObject);
    }
}
