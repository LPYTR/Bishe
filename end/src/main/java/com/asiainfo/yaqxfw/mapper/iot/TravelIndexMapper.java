package com.asiainfo.yaqxfw.mapper.iot;

import com.asiainfo.yaqxfw.entity.iot.ActualTravelData;
import com.asiainfo.yaqxfw.entity.iot.ScenicSpotInfo;
import com.asiainfo.yaqxfw.entity.iot.TravelIndex;
import com.asiainfo.yaqxfw.entity.iot.TravelInformation;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * @author 86173
 * @description 针对表【travel-index】的数据库操作Mapper
 * @createDate 2024-08-19 13:08:37
 * @Entity yaqxfw.entity/iot.Travel-index
 */
@Mapper
public interface TravelIndexMapper extends BaseMapper<TravelIndex> {
    /**
     * 获取所有景区
     * @return
     */
    List<ScenicSpotInfo> getAllScenicSpot();

    /**
     * 根据dsid获取指数信息
     * @param dsid
     * @return
     */
    List<TravelIndex> getTravelIndexByDsid(String dsid);

    /**
     * 搜索景区
     * @param scenicClass
     * @param scenicName
     * @param keyword
     * @return
     */
    List<ScenicSpotInfo> search(String scenicClass, String scenicName, String keyword,String county);

    /**
     * 获取景区实时数据
     * @param county
     * @param town
     * @param scenicName
     * @param scenicClass
     * @param wsId
     * @return
     */
    List<ActualTravelData> getActualTravelData(String county, String town, String scenicName, String scenicClass, String wsId);

    /**
     * 获取景区简介
     * @param dsid
     * @param scenicName
     * @return
     */
    List<TravelInformation> IntroductionOfScenicSpot(String dsid, String scenicName);
}
