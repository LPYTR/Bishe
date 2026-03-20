package com.asiainfo.yaqxfw.config;

import io.minio.MinioClient;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;

/**
 * @author hjg
 * createTime 2024/7/11
 **/
@Data
@Slf4j
@Component
@ConfigurationProperties(prefix = "minio")
public class MinioConfig {
    private String endpoint;
    private String accessKey;
    private String secretKey;
    private String bucketName;
    private String internetUrl;

    /**
     * 获取 MinioClient
     */
    @Bean
    public MinioClient minioClient() throws NoSuchAlgorithmException, KeyManagementException {
        return MinioClient.builder()
                .endpoint(endpoint)
                .credentials(accessKey, secretKey)
                .build();
    }


    public MinioConfig() {
        log.info("Endpoint: {}", endpoint);
        log.info("AccessKey: {}", accessKey);
        log.info("SecretKey: {}", secretKey);
        log.info("BucketName: {}", bucketName);
        log.info("InternetUrl: {}", internetUrl);
    }

}
