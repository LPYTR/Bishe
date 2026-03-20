package com.asiainfo.yaqxfw.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
@TableName("normal_forcast30Day")
public class ThirtyDayWeather implements Serializable {
    /**
     * ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;
    /**
     * 站名
     */
    private String stationName;
    /**
     * 州市
     */
    private String city;
    /**
     *要素名
     */
    private String elementName;
    /**
     * 参数
     */
    private String relativeHumidity;
    /**
     * 日期
     */
    private String date;
    /**
     * 更新日期
     */
    private Date updatTime;
}
