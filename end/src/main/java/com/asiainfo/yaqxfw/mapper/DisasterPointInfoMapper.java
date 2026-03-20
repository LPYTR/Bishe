package com.asiainfo.yaqxfw.mapper;

import com.asiainfo.yaqxfw.entity.DisasterEarlyWarning;
import com.asiainfo.yaqxfw.entity.DisasterPointInfo;
import com.asiainfo.yaqxfw.entity.RainOfGeology;
import com.asiainfo.yaqxfw.entity.Telephone;
import com.asiainfo.yaqxfw.entity.iot.ConstructionRainfall;
import com.asiainfo.yaqxfw.entity.iot.RainCapacity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author LinPeng
 * @since 2022-08-12
 */
@Mapper
public interface DisasterPointInfoMapper extends BaseMapper<DisasterPointInfo> {
    // 找到disaster_point_info表中的数id最大
    DisasterPointInfo selectIdMax();

    // 灾害隐患点降水列表展示
    List<RainOfGeology> selectRainOfGeology(@Param("county") String county, @Param("town") String town, @Param("type") String type);

    // 灾害预警展示
    List<DisasterEarlyWarning> selectDisasterEarlyWarning(@Param("county") String county, @Param("town") String town, @Param("type") String type,@Param("smsSendTime")String smsSendTime,@Param("confirmTime") String confirmTime);

    // 找到所有的类型
    List<String> listTypes();

    Integer newInsert(@Param("disa") DisasterPointInfo disasterPointInfo);

    List<DisasterPointInfo> getDowDisasterPointInfo(Map<String,String> map);

    List<Telephone> getRolesByUserIdAndRoleName();

    Integer isTelSid(DisasterPointInfo disasterPointInfo);


    List<RainCapacity> selectRainLiveAndForestList(String county, String town, String type,String diseaterClass,Boolean isTravel);
    //获取施工点的灾害信息
    List<ConstructionRainfall> getConstructionSiteRainfall(String dscalss, String county, String town);
}
