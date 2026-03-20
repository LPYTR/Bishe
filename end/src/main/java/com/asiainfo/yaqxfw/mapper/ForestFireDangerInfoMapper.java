package com.asiainfo.yaqxfw.mapper;

import com.asiainfo.yaqxfw.entity.ForestFireDangerInfo;
import com.asiainfo.yaqxfw.entity.ProductInfoNew;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * Mapper 接口
 * </p>
 *
 * @author kms
 * @since 2023-05-08
 */
@Mapper
public interface ForestFireDangerInfoMapper extends BaseMapper<ForestFireDangerInfo> {

    List<String> queryCounty(@Param("county") String county);

    List<String> queryRiskyArea(@Param("county") String county);

    Integer generateWarn(@Param("value") ProductInfoNew productInfoNew);

}
