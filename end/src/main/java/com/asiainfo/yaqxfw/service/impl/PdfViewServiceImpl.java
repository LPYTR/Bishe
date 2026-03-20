package com.asiainfo.yaqxfw.service.impl;

import com.asiainfo.yaqxfw.config.BasicConfig;
import com.asiainfo.yaqxfw.config.ClassificationConfig;
import com.asiainfo.yaqxfw.config.CountyConfig;
import com.asiainfo.yaqxfw.entity.Classification;
import com.asiainfo.yaqxfw.entity.County;
import com.asiainfo.yaqxfw.entity.Filee;
import com.asiainfo.yaqxfw.mapper.TestMapper;
import com.asiainfo.yaqxfw.service.PdfViewService;
import com.asiainfo.yaqxfw.util.DateUtil;
import com.asiainfo.yaqxfw.util.ParseTheFilename;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class PdfViewServiceImpl implements PdfViewService {

    @Autowired
    private TestMapper testMapper;

    @Autowired
    private ParseTheFilename parseTheFilename;

    @Autowired
    private DateUtil dateUtil;

    public List<String> getAllUrl(){
        return testMapper.getAllUrl();
    }

    /**
     * 1、获取当前路径下的所有文件，并存储在List<String>中
     */
    public List<String> getAllFile(){
        List<String> strings = new ArrayList<>();
        BasicConfig basicConfig = new BasicConfig();
        File file = new File(basicConfig.getPdfLocation());
        File[] files = file.listFiles();
        for(File file1 : files){
            strings.add(file1.getName());
        }
        CountyConfig countyConfig = new CountyConfig();
        return strings;
    }
    /**
     * 2、根据文件名解析分类、地区、时间
     */
    public List<Filee> getAllFileName(List<String> fileNameList) {
        ArrayList<Filee> filenameLists = new ArrayList<>();
        for(String filename : fileNameList){
            String id = parseTheFilename.getDateAndIdByFilename(filename).get(0);
            String date = parseTheFilename.getDateAndIdByFilename(filename).get(1);
            String coutySign = parseTheFilename.getDateAndIdByFilename(filename).get(2);
            Date date1 = dateUtil.parseStringToDate(date);
            Integer classificationId = parseTheFilename.getClassificationByFilename(filename);
            //String id,String fileName,String classification,String countySign,Date date
          //  filenameLists.add(new Filee(id,filename,classificationId,coutySign,date1));
        }
        return filenameLists;
    }
    public void getPdfByFileName(String fileName){
        String s = new BasicConfig().getPdfLocation() + "\\FCST_HX_TD_NULL_BXLS_20221124163000_20220195.doc";
        System.out.println("====s:" + s);
        parseTheFilename.wordToPdf(s,new BasicConfig().getToPdfLocation() + "\\" + "FCST_HX_TD_NULL_BXLS_20221124163000_20220195.pdf");
    }
    public List<Classification> getProductClassification() {
        return new ClassificationConfig().GetAllClassification();
    };

    public List<County> getAllCounty() {
        return new CountyConfig().GetAllCounty();
    }

    public List<Filee> getProductByClassification(Integer id) {
        List<Filee> fileeList = new ArrayList<>();
        for (Filee filee : this.getAllFileName(this.getAllFile())) {
            if(filee.getClassification() == id) {
                fileeList.add(filee);
            }
        }
        return fileeList;
    }
    //根据区县ID号查找产品
    public List<Filee> getProductByCounty(Integer id) {
        String s = new String();
        for (County county : new CountyConfig().GetAllCounty()) {
            if(county.getId() == id){s = county.getCountySign();}
        }
        List<Filee> fileeList = new ArrayList<>();
        for (Filee filee : this.getAllFileName(this.getAllFile())) {
            if(filee.getCountySign().equals(s)) {
                fileeList.add(filee);
            }
        }
        return fileeList;
    }

    public List<Filee> getOptionsByCountyAndClass(String countySign, String classificationSign) {
        System.out.println(countySign + " " + classificationSign);
        List<Filee> fileeList = new ArrayList<>();
        for (Filee filee : this.getAllFileName(this.getAllFile())) {
            if(filee.getCountySign().equals(countySign)) {
                fileeList.add(filee);
            }
        }
        int id = 0 ;
        for (Classification classification : new ClassificationConfig().GetAllClassification()) {
            if(classification.getClassificationSign().equals(classificationSign)) {id = classification.getId();}
        }
        System.out.println("id=" + id);
        List<Filee> fileeList1 = new ArrayList<>();
        for (Filee filee : fileeList) {
            if(filee.getClassification().equals(id)){
                fileeList1.add(filee);
            }
        }
        return  fileeList1;
    }

    @Override
    public String getPresignedObjectUrl(String item) {
        return null;
    }
}
