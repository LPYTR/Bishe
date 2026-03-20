package com.asiainfo.yaqxfw.service;

import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

/**
 * @author kms
 * @date 2022-07-2022/7/5 11:24
 * @description
 */
public interface FileUploadService {

    String uploadFile(MultipartFile file) throws Exception;

    String uploadFiles(@RequestParam("files") MultipartFile[] files) throws Exception;

    String getPresignedObjectUrl(String minioUrl) throws Exception;

    String checkLocationValid(String minioUrl);
}
