package com.asiainfo.yaqxfw.mapper;

import com.asiainfo.yaqxfw.entity.Station;
import com.asiainfo.yaqxfw.entity.iot.StationGfzx;
import com.asiainfo.yaqxfw.entity.iot.WarningDetails;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.Date;
import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author LinPeng
 * @since 2022-08-12
 */

public interface StationMapper extends BaseMapper<Station> {

    /**
     * 根据用户名获取站点信息
     * @param user
     * @return
     */
    List<Station> getStationInfoByUser(String user);

    /**
     * 根据站点id获得站点信息
     * @param wsId
     * @return
     */
    List<StationGfzx> getStationInfoByWsId(String wsId);

    /**
     * 根据站点id获取归属地
     * @param sid
     * @return
     */
    Station getStationHomePlace(String sid);

    /**
     * 根据要素数获取相关信息
     * @param wsId
     * @param updateTime
     * @param elementNum
     * @return
     */
    List<WarningDetails> getWarningDetails(String wsId, Date updateTime, int elementNum);
}
