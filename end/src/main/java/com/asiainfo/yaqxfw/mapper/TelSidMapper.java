package com.asiainfo.yaqxfw.mapper;

import com.asiainfo.yaqxfw.entity.DisasterPointInfo;
import com.asiainfo.yaqxfw.entity.TelSid;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.security.core.parameters.P;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author LinPeng
 * @since 2022-08-12
 */
@Mapper
public interface TelSidMapper extends BaseMapper<TelSid> {

    // 找到tel_sid表中的id最大值
    TelSid selectIdMax();
    Integer inserts(@Param("tel") TelSid telSid);
    Integer add(@Param("telephone") String telephone, @Param("sid") String sid);

//    Integer isTelSid(DisasterPointInfo disasterPointInfo);
}
