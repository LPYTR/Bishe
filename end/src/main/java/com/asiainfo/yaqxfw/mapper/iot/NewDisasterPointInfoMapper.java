package com.asiainfo.yaqxfw.mapper.iot;

import com.asiainfo.yaqxfw.entity.DisasterPointInfo;
import com.asiainfo.yaqxfw.entity.NewDisasterPointInfo;
import com.asiainfo.yaqxfw.entity.Telephone;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface NewDisasterPointInfoMapper extends BaseMapper<NewDisasterPointInfo> {

    DisasterPointInfo selectIdMax();

    int newInsert(@Param("disa") NewDisasterPointInfo newDisasterPointInfo);

    List<Telephone> selectPerson(String county, String town, String type);
}
