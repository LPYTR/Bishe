package com.asiainfo.yaqxfw.entity;

import cn.hutool.core.lang.copier.SrcToDestCopier;
import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.asiainfo.yaqxfw.util.StringUtils;
import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 
 * </p>
 *
 * @author LinPeng
 * @since 2022-08-12
 */
@TableName("disaster_point_info")
@ApiModel(value = "DisasterPointInfo对象", description = "disaster_point_info实体类")
@Data
public class DisasterPointInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    @ExcelProperty(value = "id",index = 0)
    private Integer id;

    @ExcelProperty(value = "dsid",index = 1)
    private String dsid;

    /**
     * 对应数据库中的class字段名，
     */
    @ExcelProperty(value = "种类",index = 2)
    @TableField(value = "class")
    private String clazz;

    @ExcelProperty(value = "名称",index = 3)
    private String dsname;

    @ExcelProperty(value = "经度",index =4 )
    private BigDecimal lon;

    @ExcelProperty(value = "纬度",index = 5)
    private BigDecimal lat;

    @ExcelProperty(value = "海拔",index = 6)
    private BigDecimal altitude;

    @ExcelProperty(value = "省份",index = 7)
    private String province;

    @ExcelProperty(value = "城市",index = 8)
    private String city;

    @ExcelProperty(value = "区县",index = 9)
    private String county;

    @ExcelProperty(value = "乡镇",index = 10)
    private String town;

    @ExcelProperty(value = "村庄",index = 11)
    private String village;

    @ExcelProperty(value = "街道",index = 12)
    private String street;

    @ExcelProperty(value = "修改时间",index = 13)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private String editTime;

    @ExcelProperty(value = "灾害类型",index = 14)
    private String type;

    @ExcelProperty(value = "责任人",index = 15)
    @TableField(exist = false)
    private String personLiable;

    @TableField(exist = false)
    @ExcelIgnore
    private String tel;

    @TableField(exist = false)
    @ExcelIgnore
    private String name;

    @TableField(exist = false)
    @ExcelIgnore
    private List<Telephone> telephones;

    @ExcelProperty(value = "错误原因",index = 16)
    @TableField(exist = false)
    private String error;


    /**
     * id检查
     * @return
     */
    public String checkId(){
        if(this.id==null){
            return "id不能为空   ";
        }
        return "";
    }

    /**
     * dsid检查
     * @return
     */
    public String checkDsid(){
        if(StringUtils.isEmpty(this.dsid)){
            return "编号不能为空   ";
        }
        return "";
    }

    /**
     * class参数检查
     * @return
     */
    public String checkClazz(){
        if(StringUtils.isEmpty(this.clazz)){
            return "种类不能为空   ";
        }
        return "";

    }

    /**
     * dsname参数检查
     * @return
     */
    public String checkDsname(){
        if(StringUtils.isEmpty(this.dsname)){
            return "名称不能为空   ";
        }
        return "";

    }

    /**
     * lon参数检查
     * @return
     */
    public String checkLon(){
        if(this.lon==null){
            return "经度不能为空   ";
        }
        return "";

    }

    /**
     * lat参数检查
     * @return
     */
    public String checkLat(){
        if(lat==null){
            return "纬度不能为空   ";
        }
        return "";

    }

    /**
     * altitude参数检查
     * @return
     */
    public String checkAltitude(){
        if(this.altitude==null){
            return "altitude不能为空   ";
        }
        return "";

    }

    /**
     * province参数检查
     * @return
     */
    public String checkProvince(){
        if(StringUtils.isEmpty(this.province)){
            return "省份不能为空   ";
        }
        return "";

    }

    /**
     * city参数检查
     * @return
     */
    public String checkCity(){
        if(StringUtils.isEmpty(this.city)){
            return "城市不能为空   ";
        }
        return "";

    }

    /**
     * town参数检查
     * @return
     */
    public String checkTown(){
        if(StringUtils.isEmpty(this.town)){
            return "镇不能为空   ";
        }
        return "";

    }

    /**
     * village参数检查
     * @return
     */
    public String checkVillage(){
        if(StringUtils.isEmpty(this.village)){
            return "村庄不能为空   ";
        }
        return "";

    }

    /**
     * street参数检查
     * @return
     */
    public String checkStreet(){
        if(StringUtils.isEmpty(this.street)){
            return "street不能为空   ";
        }
        return "";

    }

    /**
     * editTime参数检查
     * @return
     */
    public String checkEditTime(){
        if(this.editTime==null){
            return "editTime不能为空   ";
        }
        return "";

    }

    /**
     * county参数检查
     * @return
     */
    public String checkCounty(){
        if(StringUtils.isEmpty(this.county)){
            return "区县不能为空   ";
        }
        return "";

    }

    /**
     * type参数检查
     * @return
     */
    public String checkType(){
        if(this.type==null){
            return "灾害类型不能为空   ";
        }
        return "";

    }

    /**
     * 电话号码校验
     * @return
     */
    public String checkTel(){
        if(StringUtils.isEmpty(this.tel)){
            return "电话号码不能为空   ";
        }
        if(!StringUtils.isTelephoneNumber(this.tel)){
            return "电话号码不符合规范";
        }
        return "";
    }

}
