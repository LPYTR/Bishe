package com.asiainfo.yaqxfw.service.impl;


import com.asiainfo.yaqxfw.config.MinioConfig;
import com.asiainfo.yaqxfw.service.FileUploadService;
import com.asiainfo.yaqxfw.util.MinIoUtil;
import io.minio.http.Method;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.util.UUID;

/**
 * @author kms
 * @date 2022-07-2022/7/5 11:24
 * @description
 */

@Service
public class FileUploadServiceImpl implements FileUploadService {

    @Autowired
    private MinIoUtil minIoUtil;

    @Resource
    private MinioConfig minioConfig;

    @Override
    public String uploadFile(MultipartFile file) throws Exception {
        MultipartFile[] files = {file};
        return uploadFiles(files);
    }

    @Override
    public String uploadFiles(MultipartFile[] files) throws Exception {
        StringBuffer sb = new StringBuffer();
        for (MultipartFile file : files) {
            String originalFilename = file.getOriginalFilename();
            // 新文件名，避免文件名重复，造成文件替换问题
            String fileName = getName(originalFilename);
            if (fileName == null) {
                fileName = originalFilename;
            }
            //上传文件
            minIoUtil.putObject(minioConfig.getBucketName(), fileName, null, file.getInputStream(), file.getContentType());
            sb.append(minioConfig.getBucketName() + "/" + fileName).append(";");
        }
        sb.deleteCharAt(sb.length() - 1);
        return sb.toString();
    }

    @Override
    public String getPresignedObjectUrl(String minioUrl) throws Exception {
        if (StringUtils.isBlank(minioUrl)) {
            throw new Exception("请求参数为空。");
        }
        String checkResult = checkLocationValid(minioUrl);
        if (StringUtils.isNotBlank(checkResult)) {
            throw new Exception(checkResult);
        }
        String bucketName = minioUrl.substring(0, minioUrl.indexOf("/"));
        String attrName = minioUrl.substring(minioUrl.indexOf("/") + 1);
        return minIoUtil.getPresignedObjectUrl(bucketName, attrName, 7 * 24 * 60 * 60, Method.GET);
    }

    @Override
    public String checkLocationValid(String minioUrl) {
        if (StringUtils.isBlank(minioUrl)) {
            return "";
        }
        if (!minioUrl.startsWith(minioConfig.getBucketName()) || minioUrl.indexOf("/") < 0) {
            return "文件地址有误。";
        }
        return "";
    }


    //防止文件名重复
    private static String getName(String originalFilename) {
        if (originalFilename.lastIndexOf(".") < 0) {
            return originalFilename;
        }
        try {
            String type = originalFilename.substring(originalFilename.lastIndexOf("."));
            return UUID.randomUUID() + type;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
