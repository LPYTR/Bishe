package com.asiainfo.yaqxfw.mapper.iot;
import com.asiainfo.yaqxfw.entity.iot.Temperature24hVal;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
* @author 86173
* @description 针对表【temperature_24h_val】的数据库操作Mapper
* @createDate 2024-08-22 20:11:36
* @Entity .entity.Temperature24hVal
*/
public interface Temperature24hValMapper extends BaseMapper<Temperature24hVal> {

    Temperature24hVal getOneBySid(String wsId);
}




