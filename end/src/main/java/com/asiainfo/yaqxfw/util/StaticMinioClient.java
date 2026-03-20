package com.asiainfo.yaqxfw.util;

import com.asiainfo.yaqxfw.config.MinioConfig;
import io.minio.MinioClient;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;

/**
 * @author brianray
 * createTime 2020/11/4
 **/
@Component
public class StaticMinioClient {

    @Resource
    private MinioConfig minioConfig;

    public static MinioClient instance;

    public static MinioClient urlInstance;

    public static MinioClient uploadFileClient;

    public static MinioClient downloadFileClient;

    @PostConstruct
    public void setInstance() {
        instance = MinioClient.builder()
                .endpoint(minioConfig.getEndpoint())
                .credentials(minioConfig.getAccessKey(), minioConfig.getSecretKey())
                .build();
    }

    @PostConstruct
    public void setUrlInstance() {
        urlInstance = MinioClient.builder()
                .endpoint(minioConfig.getInternetUrl())
                .credentials(minioConfig.getAccessKey(), minioConfig.getSecretKey())
                .build();
    }

    @PostConstruct
    public void setUploadFileClient() {
        uploadFileClient = MinioClient.builder()
                .endpoint(minioConfig.getEndpoint())
                .credentials(minioConfig.getAccessKey(), minioConfig.getSecretKey())
                .build();
    }

    @PostConstruct
    public void setDownloadFileClient() {
        downloadFileClient = MinioClient.builder()
                .endpoint(minioConfig.getEndpoint())
                .credentials(minioConfig.getAccessKey(), minioConfig.getSecretKey())
                .build();
    }
}
