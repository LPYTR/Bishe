package com.asiainfo.yaqxfw.mapper;

import com.asiainfo.yaqxfw.entity.NormalForecast;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * <p>
 * 未来7天的各区县的天气预报数据 Mapper 接口
 * </p>
 *
 * @author kms
 * @since 2022-08-24
 */
@Mapper
public interface NormalForecastMapper extends BaseMapper<NormalForecast> {
    List<String>  lists(String name);

}
