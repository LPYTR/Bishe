package com.asiainfo.yaqxfw.mapper.iot;

import com.asiainfo.yaqxfw.entity.ProductInfo;
import com.asiainfo.yaqxfw.entity.iot.RainDisaster;
import org.apache.ibatis.annotations.Mapper;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Mapper
public interface DisasterWarningMapper {
    List<ProductInfo> selectGroundDisaster(Date startTime, Date endTime, String productArea, String productType);

    List<RainDisaster> selectRainDisaster(String productId, String type);
    Long selectRainDisasterSuccess(String productId, String type);
    Long selectRainDisasterTotal(String productId, String type);
}
