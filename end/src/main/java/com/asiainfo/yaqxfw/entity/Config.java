package com.asiainfo.yaqxfw.entity;

import com.asiainfo.yaqxfw.util.StringUtils;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * <p>
 * 地市编码
 * </p>
 *
 * @author kms
 * @since 2022-08-29
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
public class Config implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 配置类型
     */
    private String type;

    /**
     * 配置的名称
     */
    private String name;

    public boolean isWarn() {
        return "WARN".equals(this.code);
    }

    public boolean isAlarm() {
        return "ALRM".equals(this.code);
    }

    public boolean isDZZHAlarm() {
        return "FCST_ZD_DZ".equals(this.code);
    }

    public boolean isSHZHAlarm() {
        return "FCST_ZD_SH".equals(this.code);
    }

    public boolean isZHDLPreBoard() {
        return "FCST_DL_ZH".equals(this.code);
    }

    public boolean isAlarmList() {
        return "alarmFile".equals(this.type);
    }

    public boolean isMeteorologicalList() {
        return "serviceFile".equals(this.type);
    }

    /**
     * 配置的编码
     */
    private String code;


    /**
     * 配置的行业编码
     */
    private String industryName;

    /**
     * 判断前台查询时是否按行业权限来查询
     *
     * @return
     */
    public boolean searchWithIndustry() {
        return StringUtils.isNotBlank(industryName);
    }


    /**
     * 预警次数
     */
    @TableField(exist = false)
    private int alarmNum;


}
