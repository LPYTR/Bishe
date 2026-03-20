package com.asiainfo.yaqxfw.mapper;

import com.asiainfo.yaqxfw.entity.WindLive;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Component;

/**
 * <p>
 * 气温实况 Mapper 接口
 * </p>
 *
 * @author kms
 * @since 2022-09-02
 */
@Component("WindLiveMapper")
public interface WindLiveMapper extends BaseMapper<WindLive> {

}
