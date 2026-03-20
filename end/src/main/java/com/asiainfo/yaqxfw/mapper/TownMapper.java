package com.asiainfo.yaqxfw.mapper;

import com.asiainfo.yaqxfw.entity.Town;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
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
public interface TownMapper extends BaseMapper<Town> {
    List<String> getProductZone();

    List<String> selectTownsByCounty(@Param("county") String county);
}
