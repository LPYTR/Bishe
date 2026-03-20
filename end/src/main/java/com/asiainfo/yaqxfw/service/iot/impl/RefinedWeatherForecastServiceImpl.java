package com.asiainfo.yaqxfw.service.iot.impl;

import cn.hutool.core.util.StrUtil;
import com.asiainfo.yaqxfw.Exception.iot.MyRuntimeException;
import com.asiainfo.yaqxfw.entity.NormalForecast;
import com.asiainfo.yaqxfw.entity.ThirtyDayWeather;
import com.asiainfo.yaqxfw.entity.WeatherForecast;
import com.asiainfo.yaqxfw.entity.iot.WeatherForeast30Day;
import com.asiainfo.yaqxfw.entity.iot.WeatherForestResult;
import com.asiainfo.yaqxfw.mapper.NormalForecastMapper;
import com.asiainfo.yaqxfw.mapper.ThirtyDayWeatherMapper;
import com.asiainfo.yaqxfw.mapper.WeatherForecastMapper;

import com.asiainfo.yaqxfw.mapper.iot.WeatherForeast30DayMapper;
import com.asiainfo.yaqxfw.service.iot.RefinedWeatherForecastService;
import com.asiainfo.yaqxfw.util.AjaxResult;
import com.asiainfo.yaqxfw.util.DateUtils;
import com.asiainfo.yaqxfw.util.StringUtils;
import com.asiainfo.yaqxfw.util.TokenProvider;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author Shi
 * @version 1.0
 * @description: 精细化天气预报
 * @date 2024/7/7 20:47
 */
@Service
public class RefinedWeatherForecastServiceImpl implements RefinedWeatherForecastService {
    @Autowired
    private NormalForecastMapper normalForecastMapper;//未来7天
    @Autowired
    private WeatherForecastMapper weatherForecastMapper;//未来24小时
    @Autowired
    private WeatherForeast30DayMapper weatherForeast30DayMapper;

    @Override
    public WeatherForestResult weatherForecast24HList(String township) {
        WeatherForestResult weatherForestResult = new WeatherForestResult();
        if (StringUtils.isEmpty(township)) {
            throw new MyRuntimeException("乡镇信息异常！",500);
        }
        QueryWrapper<WeatherForecast> queryWrapper = new QueryWrapper<WeatherForecast>();
        queryWrapper.like("township", township);
        List<WeatherForecast> weatherForecastList = weatherForecastMapper.selectList(queryWrapper);
        if (CollectionUtils.isEmpty(weatherForecastList)){
            throw new MyRuntimeException("暂无数据！",500);
        }
        WeatherForecast weatherForecast = weatherForecastList.get(0);
        if (weatherForecast == null) {
            throw new MyRuntimeException("数据异常未找到指定数据!",500);
        }
        //构造时间
        String substring = weatherForecast.getFilename().substring(0,weatherForecast.getFilename().lastIndexOf(".")-1);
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
        List airTemperatureList = getDataList(weatherForecast.getAirTemperature());
        List rainFallList = getDataList(weatherForecast.getRainfall());
        weatherForestResult.setTemperature(airTemperatureList);
        weatherForestResult.setRainfall(rainFallList);
        weatherForestResult.setDate(dates);
        weatherForestResult.setCollecTime(weatherForecast.getDate());
        return weatherForestResult;
    }


    /**
     *
     * @param county county并不是区县而是预报镇
     * @return
     */
    @Override
    public WeatherForestResult weatherForecast7DaysList(String county) {
        WeatherForestResult weatherForestResult = new WeatherForestResult();
        if (StringUtils.isEmpty(county)) {
            throw new MyRuntimeException("参数为空！",500);
        }
        //查当天及之后7天的数据
        String[] dates = new String[7];
        for (int i = 0; i < 7; i++) {
            String date = DateUtils.getMMdd(i);
            dates[i] = date;
        }
        List<NormalForecast> forecasts = normalForecastMapper.selectList(new LambdaQueryWrapper<NormalForecast>()
                .like(NormalForecast::getCounty, county)
                .in(NormalForecast::getDate, dates)
                .orderByAsc(NormalForecast::getDate));
        if(CollectionUtils.isEmpty(forecasts)){
            throw new MyRuntimeException("暂无数据！",500);
        }
        List<String> weatherDayList = forecasts.stream().map(NormalForecast::getWeatherDay).collect(Collectors.toList());
        List<String> weatherNightList = forecasts.stream().map(NormalForecast::getWeatherNight).collect(Collectors.toList());
        List<BigDecimal> temperatureHighestList = forecasts.stream().map(NormalForecast::getTemperatureHighest).collect(Collectors.toList());
        List<BigDecimal> temperatureLowestList = forecasts.stream().map(NormalForecast::getTemperatureLowest).collect(Collectors.toList());
        weatherForestResult.setWeatherDay(weatherDayList);
        weatherForestResult.setWeatherNight(weatherNightList);
        weatherForestResult.setTemperatureHighest(temperatureHighestList);
        weatherForestResult.setTemperatureLowest(temperatureLowestList);
        weatherForestResult.setDate(dates);
        weatherForestResult.setCollecTime(forecasts.get(0).getInsertTime());
        return weatherForestResult;
    }

    @Override
    public WeatherForestResult weatherForecast30DaysList(String county) {
        WeatherForestResult weatherForestResult = new WeatherForestResult();
        if (StringUtils.isEmpty(county)) {
            throw new MyRuntimeException("地点信息获取异常！",500);
        }
        String[] dates = new String[30];
        for (int i = 0; i < 30; i++) {
            String date = DateUtils.getMMdd(i);
            dates[i] = date;
        }
        List<WeatherForeast30Day> weatherForeast30Days = weatherForeast30DayMapper.selectList(new LambdaQueryWrapper<WeatherForeast30Day>()
                .like(WeatherForeast30Day::getCounty, county)
                .in(WeatherForeast30Day::getDate, dates)
                .orderByAsc(WeatherForeast30Day::getDate));
        if(CollectionUtils.isEmpty(weatherForeast30Days)){
            throw new MyRuntimeException("暂无数据！",500);
        }
        List<String> weatherDayList = weatherForeast30Days.stream().map(WeatherForeast30Day::getWeatherDay).collect(Collectors.toList());
        List<String> weatherNightList = weatherForeast30Days.stream().map(WeatherForeast30Day::getWeatherNight).collect(Collectors.toList());
        List<BigDecimal> temperatureHighestList = weatherForeast30Days.stream().map(WeatherForeast30Day::getTemperatureHighest).collect(Collectors.toList());
        List<BigDecimal> temperatureLowestList = weatherForeast30Days.stream().map(WeatherForeast30Day::getTemperatureLowest).collect(Collectors.toList());
        weatherForestResult.setWeatherDay(weatherDayList);
        weatherForestResult.setWeatherNight(weatherNightList);
        weatherForestResult.setTemperatureHighest(temperatureHighestList);
        weatherForestResult.setTemperatureLowest(temperatureLowestList);
        weatherForestResult.setDate(dates);
        weatherForestResult.setCollecTime(weatherForeast30Days.get(0).getInsertTime());
        return weatherForestResult;
    }

    /**
     * 将数据切割为列表
     * @param dataString
     * @return
     */
    private List getDataList(String dataString){
        return  Arrays.asList(dataString.split(","));
    }

    /**
     * 时间格式化
     * @param dateList
     * @param format
     */
    private void timeFormatting(List<Date> dateList,String format) {
        for (int i = 0; i < dateList.size(); i++) {
            SimpleDateFormat sdf = new SimpleDateFormat(format);
            try {
                Date date = sdf.parse(sdf.format(dateList.get(i)));
                dateList.set(i,date);
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }
    }
    /**
     * 返回开始和结束时间
     * @param plusDay
     * @return
     */
    private Map<String,String> getTime(int plusDay){
        HashMap<String, String> map = new HashMap<>();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        LocalDateTime end = LocalDateTime.now().plusDays(plusDay);
        LocalDateTime begin = LocalDateTime.now();
        map.put("end",end.format(fmt));
        map.put("begin",begin.format(fmt));
        return map;
    }
}
