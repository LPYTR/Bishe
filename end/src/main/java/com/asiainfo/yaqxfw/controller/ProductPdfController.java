package com.asiainfo.yaqxfw.controller;

import com.asiainfo.yaqxfw.constants.Constants;
import com.asiainfo.yaqxfw.entity.Filee;
import com.asiainfo.yaqxfw.entity.ProductPdf;
import com.asiainfo.yaqxfw.entity.vo.ResponseVO;
import com.asiainfo.yaqxfw.service.ProductPdfService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.security.PermitAll;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
/**
 * PDF文档
 * @author 胡峻阁
 */
@PermitAll
@RestController
@RequestMapping("/pdf")
@CrossOrigin(originPatterns = "*", methods = {RequestMethod.GET, RequestMethod.POST})
@SuppressWarnings({"all"})
public class ProductPdfController {

    static final Logger log = LoggerFactory.getLogger(ProductPdf.class);

    @Autowired
    private ProductPdfService productPdfService;
    /**
     * 获取filee集合
     * 这里要特别注意，作者手滑了countySign改成了countSign
     * @param productPdf
     * @return
     */
    @GetMapping("/getPdf")
    public ResponseVO<List<Filee>> getPdf(String countSign, Integer classification,
                                          String beginTime, String endTime)
            throws ParseException {
        ResponseVO responseVO = new ResponseVO();
        if (countSign.equals("BFYM") && classification == 73) {
            countSign = "BXHM";
        }

        if (beginTime != null && endTime != null){
            String begin;
            String end;
            SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            SimpleDateFormat outputFormat = new SimpleDateFormat("yyyy-MM-dd");
            if (beginTime.length()>10) {
                Date beginDate = inputFormat.parse(beginTime);
                Date endDate = inputFormat.parse(endTime);
                begin = outputFormat.format(beginDate) + " 00:00:00";
                end = outputFormat.format(endDate) + " 23:59:59";
            } else {
                begin = beginTime + " 00:00:00";
                end = endTime + " 23:59:59";
            }
            responseVO.setData(productPdfService.getPdf(countSign,classification, begin ,end));
        }else {
            responseVO.setData(productPdfService.getPdf(countSign,classification, null ,null));
        }
        // ProductPdf productPdf = new ProductPdf();
        responseVO.setCode(Constants.CODE_200);
        responseVO.setInfo(Constants._SUCCESS);
        return responseVO;
    }

    /**
     * 获取minIOurl路径
     *
     * @param fileName
     * @return
     */
    @GetMapping("/getUrl")
    public ResponseVO<String> getMinIOUrl(String fileName) {
        ResponseVO responseVO = new ResponseVO();
        if (fileName == null) {
            responseVO.setCode(Constants.CODE_400);
            responseVO.setInfo(Constants.ERROR_NULL);
            return responseVO;
        } else {
            String minIOUrl = productPdfService.getMinIOUrl(fileName);
            if (minIOUrl == null) {
                responseVO.setInfo(Constants.ERROR);
                responseVO.setCode(Constants.CODE_400);
            } else {
                responseVO.setData(minIOUrl);
                responseVO.setCode(Constants.CODE_200);
                responseVO.setInfo(Constants._SUCCESS);
            }
            return responseVO;
        }

    }
}
