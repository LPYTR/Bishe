package com.asiainfo.yaqxfw.mapper.iot;

import com.asiainfo.yaqxfw.entity.LogOperation;
import com.asiainfo.yaqxfw.entity.iot.Kepu;
import com.asiainfo.yaqxfw.entity.iot.KepuList;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;


/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author GZX
 * @since 2024-07-19
 */

@Mapper
public interface KepuMapper extends BaseMapper<LogOperation> {

    List<KepuList> getList(@Param("code") String code);

    Kepu getById(@Param("id") int id);

    void add(@Param("id") int id);
}
