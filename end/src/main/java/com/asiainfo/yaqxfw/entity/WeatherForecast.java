package com.asiainfo.yaqxfw.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
@TableName("normal_forcast24hour")
public class WeatherForecast implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;
    /**
     * 乡镇
     */
    private String township;
    /**
     * 气温
     */
    private String airTemperature;
    /**
     * 雨量
     */
    private String rainfall;
    /**
     * 相对湿度
     */
    private String relativeHumidity;
    /**
     * 风速
     */
    private String windSpeed;
    /**
     * 区县
     */
    private String county;
    /**
     * 更新时间
     */
    private Date date;
    /**
     * 文件名
     */
    private String filename;

}
