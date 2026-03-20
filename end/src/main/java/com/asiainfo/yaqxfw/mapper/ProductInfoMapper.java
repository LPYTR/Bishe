package com.asiainfo.yaqxfw.mapper;

import com.alibaba.fastjson.JSONObject;
import com.asiainfo.yaqxfw.entity.LogProduct24h;
import com.asiainfo.yaqxfw.entity.ProductInfo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * Mapper 接口
 * </p>
 *
 * @author LinPeng
 * @since 2022-08-12
 */
@Mapper
public interface ProductInfoMapper extends BaseMapper<ProductInfo> {


    List<LogProduct24h> getInfo(@Param("productId") String productId,
                                @Param("county") String county,
                                @Param("town") String town,
                                @Param("telType") String telType,
                                @Param("confirmed") String confirmed,
                                @Param("name") String name,
                                @Param("tel") String tel);

    List<JSONObject> getRate(@Param("productType") String productType,
                             @Param("telType") String telType,
                             @Param("rainforcastConfirm") Integer rainforcastConfirm,
                             @Param("productConfirm") Integer productConfirm,
                             @Param("countyName") String countyName,
                             @Param("beginTime") String beginTime,
                             @Param("endTime") String endTime,
                             @Param("telCounty") String telCounty);

    List<JSONObject> getRateGroupByTown(@Param("productType") String productType,
                                        @Param("telType") String telType,
                                        @Param("rainforcastConfirm") Integer rainforcastConfirm,
                                        @Param("productConfirm") Integer productConfirm,
                                        @Param("countyName") String countyName,
                                        @Param("townName") String townName,
                                        @Param("beginTime") String beginTime,
                                        @Param("endTime") String endTime);

    List<JSONObject> getRateGroupByCity(@Param("productType") String productType,
                                        @Param("telType") String telType,
                                        @Param("rainforcastConfirm") Integer rainforcastConfirm,
                                        @Param("productConfirm") Integer productConfirm,
                                        @Param("countyName") String countyName,
                                        @Param("beginTime") String beginTime,
                                        @Param("endTime") String endTime);

    List<JSONObject> getRateCydw(@Param("productType") String productType,
                                 @Param("telType") String telType,
                                 @Param("rainforcastConfirm") Integer rainforcastConfirm,
                                 @Param("productConfirm") Integer productConfirm,
                                 @Param("countyName") String countyName,
                                 @Param("townName") String townName,
                                 @Param("beginTime") String beginTime,
                                 @Param("endTime") String endTime);

    List<JSONObject> getRateHMS(@Param("productType") String productType,
                             @Param("telType") String telType,
                             @Param("rainforcastConfirm") Integer rainforcastConfirm,
                             @Param("productConfirm") Integer productConfirm,
                             @Param("countyName") String countyName,
                             @Param("beginTime") String beginTime,
                             @Param("endTime") String endTime,
                             @Param("telCounty") String telCounty);

    List<JSONObject> getRateGroupByTownHMS(@Param("productType") String productType,
                                        @Param("telType") String telType,
                                        @Param("rainforcastConfirm") Integer rainforcastConfirm,
                                        @Param("productConfirm") Integer productConfirm,
                                        @Param("countyName") String countyName,
                                        @Param("townName") String townName,
                                        @Param("beginTime") String beginTime,
                                        @Param("endTime") String endTime);

    List<JSONObject> getRateGroupByCityHMS(@Param("productType") String productType,
                                        @Param("telType") String telType,
                                        @Param("rainforcastConfirm") Integer rainforcastConfirm,
                                        @Param("productConfirm") Integer productConfirm,
                                        @Param("countyName") String countyName,
                                        @Param("beginTime") String beginTime,
                                        @Param("endTime") String endTime);

    List<JSONObject> getRateCydwHMS(@Param("productType") String productType,
                                 @Param("telType") String telType,
                                 @Param("rainforcastConfirm") Integer rainforcastConfirm,
                                 @Param("productConfirm") Integer productConfirm,
                                 @Param("countyName") String countyName,
                                 @Param("townName") String townName,
                                 @Param("beginTime") String beginTime,
                                 @Param("endTime") String endTime);
}
