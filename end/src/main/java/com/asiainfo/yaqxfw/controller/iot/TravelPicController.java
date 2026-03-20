package com.asiainfo.yaqxfw.controller.iot;

import com.asiainfo.yaqxfw.config.MinioConfig;
import io.minio.ListObjectsArgs;
import io.minio.MinioClient;
import io.minio.Result;
import io.minio.errors.*;
import io.minio.messages.Item;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController

@Slf4j
public class TravelPicController {

    @Autowired
    private MinioClient minioClient;
    @Autowired
    private MinioConfig minioConfig;
    @RequestMapping("/travelPic")
    public Map<String, List<String>> getTravelPic() throws ServerException, InsufficientDataException, ErrorResponseException, IOException, NoSuchAlgorithmException, InvalidKeyException, InvalidResponseException, XmlParserException, InternalException {
        List<String> strings = new ArrayList<>();
        String bucketName = minioConfig.getBucketName();
        String folderName = "travel_pic";
        // 创建 ListObjectsArgs 对象
        Iterable<Result<Item>> travelPic = minioClient.listObjects(
                ListObjectsArgs.builder()
                        .bucket(bucketName)
                        .prefix(folderName)
                        .recursive(true)
                        .build()
        );
        // 处理 travelPic 的结果
        for (Result<Item> item : travelPic) {
            Item objectItem = item.get();
            strings.add(minioConfig.getInternetUrl()+"/"+bucketName+"/"+objectItem.objectName());
            System.out.println(objectItem.objectName());
        }
        Map<String, List<String>> map = new HashMap<>();
        map.put("date",strings);
        return map;
    }
}
