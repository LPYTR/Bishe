package com.asiainfo.yaqxfw.util;

import org.springframework.stereotype.Component;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

//张恒写的
@Component
public class DateUtil {
    public Date parseStringToDate(String timeString) {
        //String timeString = "2023-04-01 10:00:00";
        String pattern = "yyyyMMddHHmmss";
        SimpleDateFormat formatter = new SimpleDateFormat(pattern);
        try {
            Date date = formatter.parse(timeString);
            return date;
        } catch (ParseException e) {
            System.out.println("时间解析异常: " + e.getMessage());
            return null;
        }
    }
}
