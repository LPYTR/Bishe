package com.asiainfo.yaqxfw.service.impl;

import com.asiainfo.yaqxfw.constants.Constants;
import com.asiainfo.yaqxfw.entity.Filee;
import com.asiainfo.yaqxfw.entity.ProductPdf;
import com.asiainfo.yaqxfw.mapper.ProductPdfMapper;
import com.asiainfo.yaqxfw.service.ProductPdfService;
import io.minio.MinioClient;
import io.minio.UploadObjectArgs;
import io.minio.errors.MinioException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;

/**
 * @author hjg
 */
@Service
@SuppressWarnings({"all"})
public class ProductPdfServiceImpl implements ProductPdfService {
    @Autowired
    private ProductPdfMapper productPdfMapper;

    @Override
    public List<Filee> getPdf(String countySign, Integer classification, String beginTime, String endTime) throws ParseException {
        // 然后将这些值作为参数传递给MyBatis的查询方法
        List<Filee> files = productPdfMapper.getPdf(
                countySign,
                classification,
                beginTime,
                endTime
        );
        return files;
    }

    @Override
    public String getMinIOUrl(String fileName) {
        String url = productPdfMapper.getMinIOUrl(fileName);
        if (url == null) {
            return null;
        } else {
            return Constants.MINIO_ENDPOINT_P + Constants.MINIO_BUCKET_NAME + url;
        }
    }
}
