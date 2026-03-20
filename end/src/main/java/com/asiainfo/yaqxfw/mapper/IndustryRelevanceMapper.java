package com.asiainfo.yaqxfw.mapper;

import com.asiainfo.yaqxfw.entity.IndustryRelevance;
import com.asiainfo.yaqxfw.entity.RainLive;
import com.asiainfo.yaqxfw.entity.TemperatureLive;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 行业配置 Mapper 接口
 * </p>
 *
 * @author kms
 * @since 2022-09-09
 */
public interface IndustryRelevanceMapper extends BaseMapper<IndustryRelevance> {

    List<RainLive> getIndustryRainDetail(@Param("relevanceTable") String relevanceTable, @Param("conditon") String conditon);

    List<TemperatureLive> getIndustryTemperatureDetail(@Param("relevanceTable") String relevanceTable, @Param("conditon") String conditon);
}
