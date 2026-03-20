package com.asiainfo.yaqxfw.util;

import com.asiainfo.yaqxfw.config.ClassificationConfig;
import com.asiainfo.yaqxfw.entity.Classification;
import com.asiainfo.yaqxfw.entity.Filee;
import com.itextpdf.text.Document;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;
import fr.opensagres.poi.xwpf.converter.pdf.PdfConverter;
import fr.opensagres.poi.xwpf.converter.pdf.PdfOptions;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.springframework.stereotype.Component;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

//张恒写的
@Component
public class ParseTheFilename {
    //查询与字段匹配的文件名
    public List<Filee> parseTheFilename(List<String> filenames,String string) {
        ArrayList<Filee> filees = new ArrayList<>();
        return filees;
    }

    //将字符串倒叙，获得当前时间，期数的字符串
    public List<String> getDateAndIdByFilename(String filename) {
        ArrayList<String> strings = new ArrayList<>();
        if(compareStr("docx",filename)) {
            String reversedStr = new StringBuilder(filename).reverse().toString();  //获取倒叙后的文件名字符串
            String idString = new StringBuilder(reversedStr).substring(5, 13);  //获取倒叙后的期数
            idString = new StringBuilder(idString).reverse().toString(); //将获取到的倒叙的期数正序
            String idString1 = new StringBuilder(idString).substring(0,4);
            String idString2 = new StringBuilder(idString).substring(4,8);
            String idString3 = idString1 + "年第" + idString2 + "期";
            //get(0)期数
            strings.add(new StringBuilder(idString3).reverse().toString()); //将获取到的倒叙的期数正序并加入到返回值中
            String dateString = new StringBuilder(reversedStr).substring(14, 28); //获取倒叙后的时间\
            //get(1)时间
            strings.add(new StringBuilder(dateString).reverse().toString()); //将获取到的倒叙的时间正序并加入到返回值中
            String countySign = new StringBuilder(reversedStr).substring(29, 33); //获取倒叙后区县
            //get(2)区县
            strings.add(new StringBuilder(countySign).reverse().toString()); //将获取到的倒叙的区县正序并加入到返回值中
        }else{
            String reversedStr = new StringBuilder(filename).reverse().toString();  //获取倒叙后的文件名字符串
            String idString = new StringBuilder(reversedStr).substring(4, 12);  //获取倒叙后的期数
            idString = new StringBuilder(idString).reverse().toString(); //将获取到的倒叙的期数正序
            String idString1 = new StringBuilder(idString).substring(0,4);
            String idString2 = new StringBuilder(idString).substring(4,8);
            String idString3 = idString1 + "年第" + idString2 + "期";
            strings.add(idString3); //将获取到的倒叙的期数正序并加入到返回值中
            String dateString = new StringBuilder(reversedStr).substring(13, 27); //获取倒叙后的时间
            strings.add(new StringBuilder(dateString).reverse().toString()); //将获取到的倒叙的时间正序并加入到返回值中
            String countySign = new StringBuilder(reversedStr).substring(28, 32); //获取倒叙后区县
            strings.add(new StringBuilder(countySign).reverse().toString()); //将获取到的倒叙的时间正序并加入到返回值中
        }
        return strings;
    }
    //获取分类
    public Integer getClassificationByFilename(String filename) {
        List<Classification> classifications = new ClassificationConfig().GetAllClassification();
        for(Classification classification : classifications) {
            if(compareStr1(classification.getClassificationSign(),filename)){
                return classification.getId();
            }
        }
        return 0;
    }
    public boolean compareStr(String i,String j){
        String k = ".*" + i;
        return j.matches(k);
    }
    public boolean compareStr1(String i,String j){
        String k = i + ".*";
        return j.matches(k);
    }
    public boolean compareStr2(String i,String j){
        String k = ".*" + i + ".*";
        return j.matches(k);
    }
    public void wordToPdf(String wordPath, String pdfPath) {
        System.out.println(wordPath);
        try {
            FileInputStream fileInputStream = new FileInputStream(wordPath);
            XWPFDocument xwpfDocument = new XWPFDocument(fileInputStream);
            PdfOptions pdfOptions = PdfOptions.create();
            FileOutputStream fileOutputStream = new FileOutputStream(pdfPath);
            PdfConverter.getInstance().convert(xwpfDocument,fileOutputStream,pdfOptions);
            fileInputStream.close();
            fileOutputStream.close();
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    public static void convertWordToPdf(String inputPath, String outputPath) {
        try {
            XWPFDocument document = new XWPFDocument(new FileInputStream(inputPath));
            Document pdfDocument = new Document();
            PdfWriter writer = PdfWriter.getInstance(pdfDocument, new FileOutputStream(outputPath));
            pdfDocument.open();

            List<XWPFParagraph> paragraphs = document.getParagraphs();
            for (XWPFParagraph paragraph : paragraphs) {
                List<XWPFRun> runs = paragraph.getRuns();
                for (XWPFRun run : runs) {
                    String text = run.getText(0);
                    pdfDocument.add(new Paragraph(text));
                }
            }

            pdfDocument.close();
            writer.close();
            document.close();
            System.out.println("Word转PDF成功！");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
