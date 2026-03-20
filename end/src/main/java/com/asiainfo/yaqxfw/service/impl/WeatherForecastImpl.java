package com.asiainfo.yaqxfw.service.impl;

import com.asiainfo.yaqxfw.entity.NormalForecast;
import com.asiainfo.yaqxfw.entity.ThirtyDayWeather;
import com.asiainfo.yaqxfw.entity.WeatherForecast;
import com.asiainfo.yaqxfw.mapper.NormalForecastMapper;
import com.asiainfo.yaqxfw.mapper.ThirtyDayWeatherMapper;
import com.asiainfo.yaqxfw.mapper.WeatherForecastMapper;
import com.asiainfo.yaqxfw.service.WeatherForecastService;
import com.asiainfo.yaqxfw.util.AjaxResult;
import com.asiainfo.yaqxfw.util.DateUtils;
import com.asiainfo.yaqxfw.util.StringUtils;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

@Service
@Slf4j
public class WeatherForecastImpl extends ServiceImpl<WeatherForecastMapper, WeatherForecast> implements WeatherForecastService {
    @Autowired
    private WeatherForecastMapper weatherForecastMapper;
    @Autowired
    private NormalForecastMapper normalForecastMapper;
    @Autowired
    private ThirtyDayWeatherMapper thirtyDayWeatherMapper;

    @Override
    public AjaxResult List(String township){
        if (StringUtils.isEmpty(township)) {
            return AjaxResult.error("乡镇信息异常！");
        }
        log.info("开始查询，入参为：" + township);
        QueryWrapper<WeatherForecast> queryWrapper = new QueryWrapper<WeatherForecast>();
        queryWrapper.eq("township", township);
        WeatherForecast list = weatherForecastMapper.selectOne(queryWrapper);
        if (list == null) {
            return AjaxResult.error("数据异常未找到指定数据!");
        }
        String substring = list.getFilename().substring(0,list.getFilename().lastIndexOf(".")-1);
        String time=substring.substring(substring.length()-2,substring.length());
        Calendar instance = Calendar.getInstance();
        try {
            instance.setTime(new SimpleDateFormat("HH").parse(time));
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
        List<String> dates=new ArrayList<>();
        for (int i = 0; i < 24; i++) {
            String hh = new SimpleDateFormat("HH:mm").format(instance.getTime());
            dates.add(hh);
            instance.add(Calendar.HOUR,1);
        }
        return AjaxResult.success().put("data",list).put("date",dates);
    }


    @Override
    public AjaxResult getNormalForecast(String county) {
        if (StringUtils.isEmpty(county)) {
            return AjaxResult.error("参数为空！");
        }
        // 参数校验
        QueryWrapper<NormalForecast> queryWrapper = new QueryWrapper<NormalForecast>();
        queryWrapper.eq("county", county);
        //查当天及之后7天的数据
        String[] dates = new String[7];
        for (int i = 0; i < 7; i++) {
            String date = DateUtils.getMMdd(i);
            dates[i] = date;
        }
        queryWrapper.in("date", dates);
        queryWrapper.orderByAsc("date");
        List<NormalForecast> forecasts = normalForecastMapper.selectList(queryWrapper);
        if (forecasts.size() == 0) {
            return AjaxResult.error("暂无数据！");
        }
        return AjaxResult.success().put("data", forecasts);
    }


    @Override
    public AjaxResult getthirtyList(String county) {
        if (StringUtils.isEmpty(county)) {
            return AjaxResult.error("地点信息获取异常！");
        }
        QueryWrapper<ThirtyDayWeather> thirtyDayWeatherQueryWrapper = new QueryWrapper<>();
        List<String> elementNames = thirtyDayWeatherMapper.elementNames(county);
        if (StringUtils.isEmpty(elementNames)) {
            return AjaxResult.error("数据异常！");
        }
        ArrayList<String> elementName = new ArrayList<>();
        for (String name : elementNames) {
            if (!elementName.contains(name)) {
                elementName.add(name);
            }
        }
        String[] dates = new String[30];
        for (int i = 0; i < 30; i++) {
            String date = DateUtils.getMMdd(i);
            dates[i] = date;
//                Calendar instance = Calendar.getInstance();
//            try {
//                Date parse = new SimpleDateFormat("MM-dd").parse("08-06");
//                System.out.println(parse);
//                instance.setTime(parse);
//                instance.add(5,i);
//                String format = new SimpleDateFormat("MM-dd").format(instance.getTime());
//                System.out.println(format);
//                dates[i]=format;
//            } catch (ParseException e) {
//                throw new RuntimeException(e);
//            }
        }
        thirtyDayWeatherQueryWrapper.in("date", dates);
        thirtyDayWeatherQueryWrapper.orderByAsc("date");
        thirtyDayWeatherQueryWrapper.eq("station_name", county);
        List<ThirtyDayWeather> thirtyDayWeathers = thirtyDayWeatherMapper.selectList(thirtyDayWeatherQueryWrapper);
        HashMap<String, ArrayList> stringMapHashMap = new HashMap<>();
        System.out.println("开始排序！");
        System.out.println(thirtyDayWeathers);
        ArrayList<String> times = new ArrayList<>();
        int i = 0;
        for (String key : elementName) {
            Map jsonObject = new TreeMap<>(new MyComparator());
            ArrayList<String> value = new ArrayList<>();
            for (ThirtyDayWeather thirtyDayWeather : thirtyDayWeathers) {
                if (key.equals(thirtyDayWeather.getElementName())) {
                    jsonObject.put(thirtyDayWeather.getDate(), thirtyDayWeather.getRelativeHumidity());
                }
            }
            Set<String> keySet = jsonObject.keySet();
            Iterator it = keySet.iterator();
            while (it.hasNext()) {
                String next = (String) it.next();
                value.add((String) jsonObject.get(next));
                if (i < 1) {
                    times.add(next);
                }
            }
            if (i < 1) {
                stringMapHashMap.put("time", times);
            }
            i++;
            System.out.println(jsonObject);
            if (key.equals("850hPa风速")) {
                key = "风速";
            }
            if (key.equals("850hPa风向")) {
                key = "风向";
            }
            stringMapHashMap.put(key, value);
        }
        HashMap<String, Map> citys = new HashMap<>();
        citys.put("county", stringMapHashMap);
        return AjaxResult.success(citys);
    }

    @Override
    public AjaxResult Industry(String Industry) {
        List<String> lists = null;
        ArrayList<String> list = new ArrayList<>();
        if (StringUtils.isEmpty(Industry)) {
            return AjaxResult.error("行业名称参数不能为空");
        }
        try {
            lists = weatherForecastMapper.lists(Industry);
            lists.addAll(normalForecastMapper.lists(Industry));
            for (String va : lists) {
                if (!list.contains(va)) {
                    list.add(va);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            return AjaxResult.error("查询错误");
        }

        return AjaxResult.success("查询成功", list);
    }
}

class MyComparator implements Comparator<String> {
    @Override
    public int compare(String o1, String o2) {
        return o1.compareTo(o2);
    }
}
