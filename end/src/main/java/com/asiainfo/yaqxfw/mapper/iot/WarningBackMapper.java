package com.asiainfo.yaqxfw.mapper.iot;


import com.asiainfo.yaqxfw.entity.ProductInfo;
import com.asiainfo.yaqxfw.entity.iot.BackInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 *
 * @author GZX
 * @since 1024.7.10
 *
 */

@Mapper
public interface WarningBackMapper {
    /**
     * 获取预警回执列表
     * @param startTime
     * @param endTime
     * @param productArea
     * @param productType
     * @return
     */
    List<ProductInfo> selectGroundDisaster(Date startTime, Date endTime, String productArea, String productType);


    List<BackInfo> getBackInfoByProductId(@Param("productId") String productId, @Param("type") String type, @Param("county") String county, @Param("town") String town, @Param("sgroup") String sgroup, @Param("isBack") Integer isBack);

    List<BackInfo> getBackInfoByCondition(@Param("productId") String productId, @Param("type") String type, @Param("county") String county, @Param("town") String town, @Param("sgroup") String sgroup, @Param("isBack") Integer isBack, @Param("mode") Integer mode, @Param("msg") String msg);

    int getConfirmedNum(@Param("productId") String productId, @Param("type") String type, @Param("county") String county, @Param("town") String town, @Param("sgroup") String sgroup);

    int getNotConfirmedNum(@Param("productId") String productId, @Param("type") String type, @Param("county") String county, @Param("town") String town, @Param("sgroup") String sgroup);
}
