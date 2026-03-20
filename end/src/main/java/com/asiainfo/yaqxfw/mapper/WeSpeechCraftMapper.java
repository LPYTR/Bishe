package com.asiainfo.yaqxfw.mapper;

import com.asiainfo.yaqxfw.entity.WeSpeechCraft;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;
import java.util.Map;

/**
 * @Entity com.asiainfo.yaqxfw.entity.WeSpeechCraft
 */
public interface WeSpeechCraftMapper extends BaseMapper<WeSpeechCraft> {
    /*
    int deleteByPrimaryKey(String fcId);

    int insert(WeSpeechCraft record);

    int insertSelective(WeSpeechCraft record);

    WeSpeechCraft selectByPrimaryKey(String fcId);

    int updateByPrimaryKeySelective(WeSpeechCraft record);

    int updateByPrimaryKey(WeSpeechCraft record);
     */

    public List<WeSpeechCraft> getWeSpeechCraftByProductId(Map<String, Object> params);
}
