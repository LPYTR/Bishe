package com.asiainfo.yaqxfw.entity;

import com.asiainfo.yaqxfw.util.StringUtils;
import lombok.Data;

import java.io.Serializable;

@Data
public class ProductInfoNew extends ProductInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    private String productVillage;

    private String productTimeStr;

    public String checkProductTimeStr(){
        if(StringUtils.isBlank(this.productTimeStr)){
            return "发布时间不能为空";
        }
        return "";

    }

    public String checkProductUnit(){
        if(StringUtils.isBlank(super.getProductUnit())){
            return "发布单位不能为空";
        }
        return "";
    }

    public String checkProductClass(){
        if(StringUtils.isBlank(super.getProductUnit())){
            return "预警类型不能为空";
        }
        return "";

    }

    public String checkProductNumber(){
        if(super.getProductNumber() == null){
            return "产品期数不能为空";
        }
        if(!StringUtils.isNumeric(String.valueOf(super.getProductNumber()))){
            return "产品期数只能为数字";
        }
        return "";
    }

    public String checkProductArea(){
        if(StringUtils.isBlank(super.getProductArea())){
            return "预警区县不能为空";
        }
        return "";
    }

    public String checkProductVillage(){
        if(StringUtils.isBlank(this.productVillage)){
            return "预警区域不能为空";
        }
        return "";
    }

    public String checkProductContent(){
        if(StringUtils.isBlank(super.getProductContent())){
            return "预警内容不能为空";
        }
        return "";
    }

}
