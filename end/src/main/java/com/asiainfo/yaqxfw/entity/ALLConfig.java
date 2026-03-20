package com.asiainfo.yaqxfw.entity;

import com.asiainfo.yaqxfw.util.StringUtils;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.regex.Pattern;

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
public class ALLConfig implements Serializable {

    private static final long serialVersionUID = 1L;

    private static final String ALARM_FILE = "alarmFile";
    private static final String SERVICE_FILE = "serviceFile";
    private static final String WARN = "WARN";
    private static final String WARN_FILE_NAME = "预警信号";
    private static final String ALRM = "ALRM";
    private static final String ALRM_FILE_NAME = "预警";
    private static final String ACTION_JC = "JC";


    /**
     * 是否为预警信息或预期文件，这两类文件名中的要素更多
     *
     * @return
     */
    public boolean isWarnOrAlrm() {
        return WARN.equals(this.fileCode) || ALRM.equals(this.fileCode);
    }

    /**
     * 是否为预警信息或预期文件，这两类文件名中的要素更多
     *
     * @return
     */
    public boolean isWarnOrAlrm(String fileName) {
        return WARN_FILE_NAME.equals(fileName) || ALRM_FILE_NAME.equals(fileName);
    }


    /**
     * 文件大类(暂时只有alarmFile、serviceFile两类)
     */
    private String type;

    /**
     * 文件类型名称
     */
    private String fileName;

    /**
     * 区分文件类型的code
     */
    private String fileCode;

    /**
     * 配置的行业编码
     */
    private String industryName;

    /**
     * 告警类型，比如大风、冰暴
     */
    private String alarmName;

    /**
     * 告警类型编码
     */
    private String alarmCode;


    /**
     * 告警的级别
     */
    private String levelName;

    /**
     * 黄色、橙色、红色
     */
    private String levelCode;


    /**
     * 动作名称
     */
    private String actionName;

    /**
     * 动作名称编码
     */
    private String actionCode;

    public boolean isJCAction() {
        return ACTION_JC.equals(actionCode);
    }


    /**
     * 区县名称
     */
    private String countyName;


    /**
     * 区县编码
     */
    private String countyCode;


    public ALLConfig checkType(String fileName, boolean isMeteorologicalServic) {
        if (StringUtils.isBlank(fileName)) {
            return null;
        }
        if (isMeteorologicalServic) {
            if (ALARM_FILE.equals(this.type)) {
                return null;
            }
        } else {
            if (SERVICE_FILE.equals(this.type)) {
                return null;
            }
        }

        if (WARN.equals(this.fileCode) || ALRM.equals(this.fileCode)) {
            //预警信息和预警服务的服务
            //表达式
            String pattern = "^" + fileCode + ".*" + alarmCode + ".*" + levelCode + ".*" + actionCode + ".*" + countyCode + ".*";
            if (Pattern.matches(pattern, fileName)) {
                return this;
            }
        } else {
            //是气象服务文件或地质灾害气象风险预警、山洪气象风险预警
            //表达式
            String pattern = "^" + fileCode + ".*" + countyCode + ".*";
            if (Pattern.matches(pattern, fileName)) {
                return this;
            }
        }
        return null;
    }


    public String getFullCHName() {
        if (WARN.equals(this.fileCode) || ALRM.equals(this.fileCode)) {
            //预警和告警的服务
            return countyName + alarmName + levelName + fileName;
        } else {
            //是气象服务文件
            return countyName + fileName;
        }
    }

}
