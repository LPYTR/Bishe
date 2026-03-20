package com.asiainfo.yaqxfw.config;

import com.asiainfo.yaqxfw.entity.ClassOptions;
import com.asiainfo.yaqxfw.entity.Classification;
import com.asiainfo.yaqxfw.entity.County;
import com.asiainfo.yaqxfw.entity.CountyOptions;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

//张恒写的
@Data
public class CountyConfig {

    public List<County> GetAllCounty() {
        ArrayList<County> countyLists = new ArrayList<>();
        countyLists.add(new County(1,"雅安市气象台","BFYM"));
        countyLists.add(new County(2,"名山区气象台","BXMA"));
        countyLists.add(new County(3,"天全县气象台","BXTQ"));
        countyLists.add(new County(4,"芦山县气象台","BXLS"));
        countyLists.add(new County(5,"宝兴县气象台","BXBX"));
        countyLists.add(new County(6,"荥经县气象台","BXRJ"));
        countyLists.add(new County(7,"汉源县气象台","BXHM"));
        countyLists.add(new County(8,"石棉县气象台","BXSM"));
        return countyLists;
    }
    public String GetAllCountySignToString(){
        String s = "aa";
        for (County county : this.GetAllCounty()) {
            s = s + county.getCountySign();
        }
        s = s +"aa";
        return s;
    }
    public List<CountyOptions> getCountyAndClass(){
        List<ClassOptions> objects = new ArrayList<>();
        for (Classification classification : new ClassificationConfig().GetAllClassification()) {
            objects.add(new ClassOptions(classification.getClassificationSign(),classification.getClassificationName()));
        }
        List<CountyOptions> object = new ArrayList<>();
        for (County county : new CountyConfig().GetAllCounty()) {
            object.add(new CountyOptions(county.getCountySign(),county.getCountyName(),objects));
        }
        return object;
    }
}
