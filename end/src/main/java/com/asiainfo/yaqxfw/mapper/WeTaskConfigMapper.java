package com.asiainfo.yaqxfw.mapper;

import com.asiainfo.yaqxfw.entity.WeTaskConfig;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;
import java.util.Map;

/**
 * @Entity com.asiainfo.yaqxfw.entity.WeTaskConfig
 */
public interface WeTaskConfigMapper extends BaseMapper<WeTaskConfig> {
    /*
    int deleteByPrimaryKey(String configCode);

    int insert(WeTaskConfig record);

    int insertSelective(WeTaskConfig record);

    WeTaskConfig selectByPrimaryKey(String configCode);

    int updateByPrimaryKeySelective(WeTaskConfig record);

    int updateByPrimaryKey(WeTaskConfig record);
     */

    public List<WeTaskConfig> getWeTaskConfigList(Map<String, Object> params);
}
