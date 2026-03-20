package com.asiainfo.yaqxfw.entity;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.asiainfo.yaqxfw.util.StringUtils;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * <p>
 *
 * </p>
 *
 * @author LinPeng
 * @since 2022-08-12
 */
@ApiModel(value = "Telephone对象", description = "telephone实体类")
@Data
@EqualsAndHashCode
public class Telephone implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "tel", type = IdType.INPUT)
    @ApiModelProperty("电话号码，11位")
    @ExcelProperty(value = "电话", index = 0)
    private String tel;
    @ExcelProperty(value = "姓名", index = 1)
    private String name;
    @ExcelProperty(value = "省份", index = 2)
    @ApiModelProperty("省")
    private String province;
    @ExcelProperty(value = "城市", index = 3)
    @ApiModelProperty("市")
    private String city;

    @ExcelProperty(value = "区县", index = 4)
    @ApiModelProperty("县区")
    private String county;

    @ExcelProperty(value = "乡镇", index = 5)
    @ApiModelProperty("乡镇")
    private String town;

    @ExcelProperty(value = "村庄", index = 6)
    private String village;

    @ExcelProperty(value = "街道", index = 7)
    private String street;

    @ExcelProperty(value = "单位", index = 8)
    @ApiModelProperty("单位")
    private String unit;

    @ExcelProperty(value = "服务级别", index = 9)
    @ApiModelProperty("服务级别,1-5共5级")
    private Integer slevel;

    @ExcelProperty(value = "灾害类型", index = 10)
    private String type;

    @ExcelProperty(value = "所属行业", index = 11)
    private String sgroup;

    @ExcelProperty(value = "最后服务时间", index = 12)
    @ApiModelProperty("最后服务时间")
    private String lastServiceTime;

//    @ApiModelProperty("最后服务时间")
//    private Date lastServiceTime;

    @ExcelProperty(value = "服务总次数", index = 13)
    @ApiModelProperty("服务总次数")
    private Integer serviceCount;

    @ExcelProperty(value = "职位", index = 14)
    @ApiModelProperty("职位")
    private String featrueLabel;

    @ExcelIgnore
    private Integer frequency;

    @ExcelProperty(value = "产品接收范围", index = 17)
    private String product;

    @ExcelProperty(value = "编辑时间", index = 18)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String editTime;
    //    @ExcelProperty(converter = CustomDateConverter.class)
//    private Date editTime;
    @TableField("is_old_phone")
    @ExcelProperty(value = "是否老年机", index = 20)
    private Boolean isoldphone;

    @ExcelProperty(value = "短期预警是否回执", index = 15)
    private Boolean productConfirm;

    @ExcelProperty(value = "职责", index = 19)
    private String duty;

    @ExcelProperty(value = "短时强降水回执", index = 16)
    private Boolean rainforcastConfirm;

    @ExcelProperty(value = "错误原因", index = 21)
    @TableField(exist = false)
    private String error;

    /**
     * 电话号码检查
     *
     * @return
     */
    public String checkTel() {
        if (StringUtils.isEmpty(this.tel)) {
            return "电话号码不为空;";
        }
        if (!StringUtils.isTelephoneNumber(this.tel)) {
            return "电话号码不符合规范;";
        }
        return "";
    }

    /**
     * 姓名检查
     *
     * @return
     */
    public String checkName() {
        if (StringUtils.isEmpty(this.name)) {
            return "姓名不能为空;";
        }
        return "";
    }

    /**
     * 省份检查
     *
     * @return
     */
    public String checkProvince() {
        if (StringUtils.isEmpty(this.province)) {
            return "省份字段不能为空;";
        }
        return "";
    }

    /**
     * 市区检查
     *
     * @return
     */
    public String checkCity() {
        if (StringUtils.isEmpty(this.city)) {
            return "城市字段不能为空;";
        }
        return "";
    }

    /**
     * 县区检查
     *
     * @return
     */
    public String checkCounty() {
        if (StringUtils.isEmpty(this.county)) {
            return "区县字段不能为空;";
        }
        return "";
    }

    /**
     * 乡镇检查
     *
     * @return
     */
    public String checkTown() {
        if (StringUtils.isEmpty(this.town)) {
            return "乡镇字段不能为空;";
        }
        return "";
    }

    /**
     * 服务级别检查
     *
     * @return
     */
    public String checkSlevel() {
        if (this.slevel == null) {
            return "服务级别不能为空;";
        }
        if (this.slevel.intValue() < 1 || this.slevel.intValue() > 5) {
            return "服务级别,1-5共5级;";
        }
        return "";
    }

    /**
     * type字段检查
     *
     * @return
     */
    public String checkType() {
        if (StringUtils.isEmpty(this.type)) {
            return "灾害类型字段不能为空;";
        }
        return "";
    }

    /**
     * sgroup字段检查
     *
     * @return
     */
    public String checkSgroup() {
        if (StringUtils.isEmpty(this.sgroup)) {
            return "所属行业字段不能为空;";
        }
        return "";
    }

    public String checkProductConfirm() {
        if (this.productConfirm == null) {
            return "短期预警是否回执不能为空;";
        }
        return "";
    }

    /**
     * 职位检查
     *
     * @return
     */
    public String checkFeatrueLabel() {
        if (StringUtils.isEmpty(this.featrueLabel)) {
            return "职位不能为空;";
        }
        return "";
    }


    /**
     * 职责检查
     *
     * @return
     */
    public String checkDuty() {
        if (StringUtils.isEmpty(this.duty)) {
            return "防灾职责不能为空;";
        }
        return "";
    }

    /**
     * 职责检查
     *
     * @return
     */
    public String checkOldPhone() {
        if (this.isoldphone == null) {
            return "是否老年机不能为空;";
        }
        return "";
    }

    /**
     * 职责检查
     *
     * @return
     */
    public String checkFrequency() {
        if (this.frequency == null) {
            return "是否接收雨量靶向告警不能为空;";
        }
        return "";
    }


    /**
     * 职责检查
     *
     * @return
     */
    public String checkRainforcastConfirm() {
        if (this.rainforcastConfirm == null) {
            return "短时强降水回执不能为空;";
        }
        return "";
    }


    public boolean isCityUser() {
        return "雅安".equals(this.town);
    }

    public boolean isCountyUser() {
        return "名山".equals(this.town) ||
                "天全".equals(this.town) ||
                "宝兴".equals(this.town) ||
                "汉源".equals(this.town) ||
                "石棉".equals(this.town) ||
                "经开".equals(this.town) ||
                "芦山".equals(this.town) ||
                "荥经".equals(this.town) ||
                "雨城".equals(this.town);
    }

}
