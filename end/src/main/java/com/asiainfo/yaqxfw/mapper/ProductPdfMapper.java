package com.asiainfo.yaqxfw.mapper;

import com.asiainfo.yaqxfw.entity.Filee;
import com.asiainfo.yaqxfw.entity.ProductPdf;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
/**
 * @author 胡峻阁
 */
@Mapper
@SuppressWarnings({"all"})
public interface ProductPdfMapper {
    List<Filee> getPdf(String countySign, Integer classification, String beginTime, String endTime);
    // 这里报错不用管 sqlServer的语法
    @Select("select top 1 minio_url from dbo.product_pdf where file_name=#{fileName} ")
    String getMinIOUrl(String fileName);
}
