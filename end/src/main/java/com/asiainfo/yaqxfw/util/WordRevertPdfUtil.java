package com.asiainfo.yaqxfw.util;

import com.aspose.words.Document;
import com.aspose.words.License;
import com.aspose.words.SaveFormat;
import junit.framework.Test;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

public class WordRevertPdfUtil {

    public static boolean getLicense() {
        boolean result = false;
        try {
            InputStream is = Test.class.getClassLoader().getResourceAsStream("license.xml"); // license.xml应放在..\WebRoot\WEB-INF\classes路径下
            License aposeLic = new License();
            aposeLic.setLicense(is);
            result = true;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }

    public static boolean doc2pdf(String inPath, String outPath) {
        if (!getLicense()) { // 验证License 若不验证则转化出的pdf文档会有水印产生
            return false;
        }
        System.out.println(inPath);
        System.out.println(outPath);
        FileOutputStream os = null;
        try {
            long old = System.currentTimeMillis();
            File file = new File(outPath); // 新建一个空白pdf文档
            os = new FileOutputStream(file);
            Document doc = new Document(inPath); // Address是将要被转化的word文档
            doc.save(os, SaveFormat.PDF);// 全面支持DOC, DOCX, OOXML, RTF HTML, OpenDocument, PDF,
            // EPUB, XPS, SWF 相互转换
            long now = System.currentTimeMillis();
            System.out.println("pdf转换成功，共耗时：" + ((now - old) / 1000.0) + "秒"); // 转化用时
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            if (os != null) {
                try {
                    os.flush();
                    os.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        return true;
    }

    public static boolean creatPDF(String url, String name) {
        boolean is = false;
        try {
            // Creating PDF document object
            PDDocument document = new PDDocument();

            // Add an empty page to it
            document.addPage(new PDPage());

            // Saving the document
            document.save(url + "/" + name + ".pdf");
            System.out.println(name + "文件创建成功！");

            // Closing the document
            document.close();
            is = true;
        } catch (Exception e) {
            is = false;
            System.out.println(name + "文件创建出错！");
        }

        return is;
    }

    public static void main(String[] arg) {
        String docPath = "C:\\Users\\ai-wangxy3\\Desktop\\新建文件夹\\FCST_JC_KB_NULL_BXBX_20220815082200_20220066.doc";
        //creatPDF("C:\\Users\\Administrator\\Desktop","test22");
        String pdfPath = "C:\\Users\\ai-wangxy3\\Desktop\\新建文件夹\\FCST_JC_KB_NULL_BXBX_20220815082200_20220066.pdf";
        WordRevertPdfUtil.doc2pdf(docPath, pdfPath);
    }
}


