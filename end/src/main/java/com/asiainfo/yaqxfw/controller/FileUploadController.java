package com.asiainfo.yaqxfw.controller;


import com.asiainfo.yaqxfw.service.FileUploadService;
import com.asiainfo.yaqxfw.util.AjaxResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

//单和多文件上传
@RestController
@Slf4j
@RequestMapping("/file")
public class FileUploadController {

    @Autowired
    private FileUploadService fileUploadService;


    //单文件
    @PostMapping("/uploadFile")
    public AjaxResult uploadFile(@RequestParam("file") MultipartFile file) {
        // 存储上传成功的文件名，响应给客户端
        try {
            return AjaxResult.success(fileUploadService.uploadFile(file));
        } catch (Exception e) {
            e.printStackTrace();
            return AjaxResult.error();
        }
    }

    //多文件
    //返回实际文件名，并用;分开
    @PostMapping("/uploadFiles")
    public AjaxResult uploadFile(@RequestParam("files") MultipartFile[] files) {
        // 存储上传成功的文件名，响应给客户端
        if (files.length <= 0) {
            return AjaxResult.error("请选择文件");
        }
        try {
            return AjaxResult.success(fileUploadService.uploadFiles(files));
        } catch (Exception e) {
            e.printStackTrace();
            return AjaxResult.error();
        }

    }


    //获取文件地址
    @GetMapping("/getPresignedObjectUrl")
    public AjaxResult getPresignedObjectUrl(@RequestParam(value = "minioUrl", required = true) String minioUrl) {
        try {
            return AjaxResult.success(fileUploadService.getPresignedObjectUrl(minioUrl));
        } catch (Exception e) {
            e.printStackTrace();
            return AjaxResult.error(e.getMessage());
        }
    }


}
