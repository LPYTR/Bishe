package com.asiainfo.yaqxfw.service;

import com.asiainfo.yaqxfw.entity.Classification;
import com.asiainfo.yaqxfw.entity.County;
import com.asiainfo.yaqxfw.entity.Filee;

import java.util.List;

//张恒写的
public interface PdfViewService {

    List<String> getAllUrl();
    List<String> getAllFile();
    List<Filee> getAllFileName(List<String> Filee);

    void getPdfByFileName(String fileName);
    List<Classification> getProductClassification();

    List<County> getAllCounty();

    List<Filee> getProductByClassification(Integer id);

    List<Filee> getProductByCounty(Integer id);

    List<Filee> getOptionsByCountyAndClass(String countySign, String classificationSign);

    String getPresignedObjectUrl(String item);
}
