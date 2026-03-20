package com.asiainfo.yaqxfw.entity;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * <p>
 *
 * </p>
 *
 * @author LinPeng
 * @since 2022-08-12
 */
@ApiModel(value = "Station对象", description = "station实体类")
@Data
public class Station implements Serializable {

    private static final long serialVersionUID = 1L;

    private BigDecimal length;

    private Integer id;

    private String sid;

    private String sname;

    private BigDecimal lon;

    private BigDecimal lat;

    private BigDecimal altitude;

    private String province;

    private String city;

    private String county;

    private String town;

    private String village;

    private String street;

    private BigDecimal thresholdRain24;

    private BigDecimal thresholdRain12;

    private BigDecimal thresholdRain6;

    private BigDecimal thresholdRain3;

    private BigDecimal thresholdRain2;

    private BigDecimal thresholdRain1;

    private BigDecimal thresholdTmax;

    private BigDecimal thresholdTmin;

    private BigDecimal thresholdWindspeed;

    private Integer thresholdVisibility;

    private Integer elementNum;

    public boolean containsRain() {
        return elementNum == 1 || elementNum == 2 || elementNum == 4 || elementNum == 6;
    }

    public boolean containsTemperaturen() {
        return elementNum == 2 || elementNum == 4 || elementNum == 6;
    }

    public boolean containsWind() {
        return elementNum == 4 || elementNum == 6;
    }

    public boolean containsHumidity() {
        return elementNum == 6;
    }
}
