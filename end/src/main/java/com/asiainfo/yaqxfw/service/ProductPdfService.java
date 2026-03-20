package com.asiainfo.yaqxfw.service;

import com.asiainfo.yaqxfw.entity.Filee;
import com.asiainfo.yaqxfw.entity.ProductPdf;
import com.asiainfo.yaqxfw.entity.vo.ResponseVO;

import java.text.ParseException;
import java.util.List;

@SuppressWarnings({"all"})
public interface ProductPdfService {
    List<Filee> getPdf(String countySign, Integer classification, String beginTime, String endTime) throws ParseException;

    String getMinIOUrl(String fileName);
}
