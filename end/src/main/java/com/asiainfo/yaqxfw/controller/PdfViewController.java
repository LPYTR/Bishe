package com.asiainfo.yaqxfw.controller;

import com.asiainfo.yaqxfw.config.BasicConfig;
import com.asiainfo.yaqxfw.config.ClassificationConfig;
import com.asiainfo.yaqxfw.config.CountyConfig;
import com.asiainfo.yaqxfw.entity.*;
import com.asiainfo.yaqxfw.service.PdfViewService;
import com.asiainfo.yaqxfw.util.ParseTheFilename;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.annotation.security.PermitAll;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

//张恒写的
@RestController
@CrossOrigin
@Tag(name = "相关API")
@PermitAll
@RequestMapping("/pdf")
public class PdfViewController {

    static final Logger log = LoggerFactory.getLogger(PdfViewController.class);

    @Autowired
    private PdfViewService pdfViewService;

    @Autowired
    private ParseTheFilename parseTheFilename;

    // @GetMapping("getAllPdf")
    public ResponseEntity<List<String>> upload() throws Exception{
        // 遍历数据库 获取fileName/url
        List<String> urls= pdfViewService.getAllUrl();
        List<String> urlsCopy = new ArrayList<>();
        Iterator<String> iterator = urls.iterator();
        while (iterator.hasNext()) {
            String url = iterator.next();
            iterator.remove();
            urlsCopy.add("https://816i9307t1.vicp.fun/" + "yaqxfw/" + url);
        }
        // 返回最终的访问路径
        return ResponseEntity.ok(urlsCopy);
    }

    @Operation(summary ="根据文件名获取pdf文件")
    @RequestMapping(value="/getPdfProduct/{fileName}",method = RequestMethod.GET)
    @ResponseBody
    public ResponseEntity<Resource> getPdfProduct(@PathVariable(value = "fileName")String fileName) {
        try {
            String pdfPath = new BasicConfig().getSzLocation();

            for (County county : new CountyConfig().GetAllCounty()) {
                if(parseTheFilename.compareStr2(county.getCountySign(),fileName)){
                    pdfPath = new BasicConfig().getPdfLocation();
                }
            }

            pdfPath = pdfPath + "\\" + fileName;
            Path filePath = Paths.get(pdfPath).normalize();
            Resource resource = new UrlResource(filePath.toUri());
            if (resource.exists() || resource.isReadable()) {
                HttpHeaders header = new HttpHeaders();
                header.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + fileName);

                return ResponseEntity.ok()
                        .headers(header)
                        .contentType(MediaType.APPLICATION_PDF)
                        .body(resource);
            } else {
                throw new RuntimeException("Could not find or read the PDF file!");
            }
        } catch (Exception e) {
            throw new RuntimeException("Error downloading PDF file: " + e.getMessage());
        }
    }

    @Operation(summary ="获取所有产品类型")
    @RequestMapping(value="/getProductClassification",method = RequestMethod.GET)
    @ResponseBody
    public Result getProductClassification(){
        List<Classification> classificationList = pdfViewService.getProductClassification();
        return new Result(ResultCode.SUCCESS,classificationList);
    }
    @Operation(summary ="获取所有区县")
    @RequestMapping(value="/getAllCounty",method = RequestMethod.GET)
    @ResponseBody
    public Result getAllCounty(){
        List<County> allCounty = pdfViewService.getAllCounty();
        System.out.println(allCounty.toString());
        return new Result(ResultCode.SUCCESS,allCounty);
    }
    /**
    @Operation(summary ="获取分类获取产品") //没用
    @RequestMapping(value="/getProductByClassification/{id}",method = RequestMethod.GET)
    @ResponseBody
    public Result getProductByClassification(@PathVariable(value = "id")Integer id){
        System.out.println("id:" + id);
        List<Filee> productByClassification = pdfViewService.getProductByClassification(id);
        return new Result(ResultCode.SUCCESS,this.sortList(productByClassification));
    }*/
    @Operation(summary ="根据发布单位获取产品")
    @RequestMapping(value="/getProductByCounty/{id}",method = RequestMethod.GET)
    @ResponseBody
    public Result getProductByounty(@PathVariable(value = "id")Integer id){
        System.out.println("id:" + id);
        List<Filee> productByClassification = pdfViewService.getProductByCounty(id);
        return new Result(ResultCode.SUCCESS,this.sortList(productByClassification));
    }
    @Operation(summary ="获取选择菜单")
    @RequestMapping(value="/getOptions",method = RequestMethod.GET)
    @ResponseBody
    public Result getOptions(){
        return new Result(ResultCode.SUCCESS,new CountyConfig().getCountyAndClass());
    }
    @Operation(summary ="根据发布单位、产品类型获取产品")
    @RequestMapping(value="/getOptionsByCountyAndClass",method = RequestMethod.GET)
    @ResponseBody
    public Result getOptionsByCountyAndClass(@RequestParam Map<String,String> map){
        List<Filee> optionsByCountyAndClass = pdfViewService.getOptionsByCountyAndClass(map.get("0"),map.get("1") );
        return new Result(ResultCode.SUCCESS,this.sortList(optionsByCountyAndClass));
    }
    /***/
    @Operation(summary ="根据Href获取产品")
    @RequestMapping(value="/getAllProductByHref/{href}",method = RequestMethod.GET)
    @ResponseBody
    public Result getProductByounty(@PathVariable(value = "href")String href){
        if(href.equals("dfview")){
            return new Result(ResultCode.SUCCESS);
        } else{
            String countySign = href.substring(0,4);
            String classificationId = href.replace(countySign,"");
            int id = Integer.parseInt(classificationId);
            String classificationSign = "";
            for (Classification classification : new ClassificationConfig().GetAllClassification()) {
                if(classification.getId().equals(id)){
                    classificationSign = classification.getClassificationSign();
                }
            }
            System.out.println("countySign:" + countySign + "; classificationId:" + id);
            List<Filee> optionsByCountyAndClass = pdfViewService.getOptionsByCountyAndClass(countySign,classificationSign);
            return new Result(ResultCode.SUCCESS,this.sortList(optionsByCountyAndClass));
        }
    }

    //将List集合按照时间排序
    public List<Filee> sortList(List<Filee> filees) {
        filees.sort((t2,t1) -> t1.getDate().compareTo(t2.getDate()));
        return filees;
    }

}
