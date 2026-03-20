package com.asiainfo.yaqxfw.mapper;

import com.asiainfo.yaqxfw.entity.DisasterPointInfo;
import com.asiainfo.yaqxfw.entity.TelSid;
import com.asiainfo.yaqxfw.entity.Telephone;
import com.asiainfo.yaqxfw.entity.iot.HazardContact;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.security.core.parameters.P;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author LinPeng
 * @since 2022-08-12
 */
@Mapper
public interface TelephoneMapper extends BaseMapper<Telephone> {
    List<String> getTypeOfSgroup();
    Integer updates(@Param("tel") Telephone telephone, @Param("oldPhone")String phone,@Param("oldeType") String oldeType);

    List<Telephone> getTelephoes(@Param("disas") DisasterPointInfo disasterPointInfo,@Param("type")boolean type);
    //获取危险点联系人
    List<HazardContact> selectHazardContactList(String disasterId,String type);

    List<Telephone> getTelephoesNew(@Param("sid") String sid,@Param("type") String type);
}
