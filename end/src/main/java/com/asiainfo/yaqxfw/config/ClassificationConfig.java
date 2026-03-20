package com.asiainfo.yaqxfw.config;

import com.asiainfo.yaqxfw.entity.Classification;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;
//张恒写的
@Data
public class ClassificationConfig {
    public List<Classification> GetAllClassification() {
            ArrayList<Classification> classificationLists = new ArrayList<>();
        classificationLists.add(new Classification(1,"短时临近天气预报","FCST_DL_ZH_"));
        classificationLists.add(new Classification(2,"气象信息快报","FCST_JC_KB_"));
        classificationLists.add(new Classification(3,"雨量现报","FCST_JC_QB_"));
        classificationLists.add(new Classification(4,"重大气象信息专报","FCST_JC_ZB_"));
        classificationLists.add(new Classification(5,"地质灾害气象风险预警","FCST_ZD_DZ_"));
        classificationLists.add(new Classification(6,"森林火险预报（三天）","FCST_HX_TD_"));
        classificationLists.add(new Classification(7,"森林火险预报月报","FCST_HX_YB_"));
        classificationLists.add(new Classification(8,"山洪气象风险预警","FCST_ZD_SH_"));
        classificationLists.add(new Classification(9,"72小时天气预报","FCST_ZD_TD_"));
        classificationLists.add(new Classification(10,"天气旬报","FCST_ZD_AB_"));
        return classificationLists;
    }

}
