package com.asiainfo.yaqxfw.util;

import com.asiainfo.yaqxfw.entity.Location;
import lombok.extern.slf4j.Slf4j;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLConnection;

/**
 * @author kms
 * @date 2022-09-2022/9/7 10:22
 * @description
 */
@Slf4j
public class MapUtils {

    //百度地图的访问密码串
    //private static String MAP_AK = "h7atQd0RN341huGoS7QqnCuDAmctE2GG";
    private static String MAP_AK = "ELN0HAM5ttPFGIInGtsAY4t27GorPuEB";

    /**
     * 根据经纬度调用百度API获取 地理位置信息，根据经纬度
     *
     * @param lon 经度
     * @param lat 纬度
     * @return
     */
    //由于百度接口要收费了，因此不在调用百度接口，默认返回雨城区
    public static Location getAddressInfoByLonAndLat(String lon, String lat) {
        /*JSONObject obj = new JSONObject();
        String location = lat + "," + lon;
        //百度url  coordtype :bd09ll（百度经纬度坐标）、bd09mc（百度米制坐标）、gcj02ll（国测局经纬度坐标，仅限中国）、wgs84ll（ GPS经纬度）
        String url = "https://api.map.baidu.com/reverse_geocoding/v3/?ak=" + MAP_AK + "&output=json&coordtype=wgs84ll&location=" + location;
        try {
            String json = loadJSON(url);
            obj = JSONObject.parseObject(json);
            log.info(obj.toString());
            // status:0 成功
            String success = "0";
            String status = obj.getString("status");
            if (success.equals(status)) {
                JSONObject addressComponent = obj.getJSONObject("result").getJSONObject("addressComponent");
                Location address = new Location();
                address.setCountry(addressComponent.getString("country"));
                address.setProvince(addressComponent.getString("province"));
                address.setCity(addressComponent.getString("city"));
                address.setDistrict(addressComponent.getString("district"));
                return address;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
        return null;*/
        Location address = new Location();
        address.setCountry("中国");
        address.setProvince("四川省");
        address.setCity("雅安市");
        address.setDistrict("雨城区");
        return address;
    }

    public static String loadJSON(String url) {
        StringBuilder json = new StringBuilder();
        try {
            URL oracle = new URL(url);
            URLConnection yc = oracle.openConnection();
            BufferedReader in = new BufferedReader(new InputStreamReader(yc.getInputStream(), "UTF-8"));
            String inputLine = null;
            while ((inputLine = in.readLine()) != null) {
                json.append(inputLine);
            }
            in.close();
        } catch (MalformedURLException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return json.toString();
    }
}
