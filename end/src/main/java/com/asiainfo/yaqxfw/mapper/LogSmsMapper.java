package com.asiainfo.yaqxfw.mapper;

import com.asiainfo.yaqxfw.entity.LogSms;
import com.asiainfo.yaqxfw.entity.iot.RainfallWarningStatistics;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDate;
import java.time.LocalDateTime;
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
public interface LogSmsMapper extends BaseMapper<LogSms> {
    /**|
     * 雨量告警产品发送统计
     * @param begin
     * @param end
     * @param county
     * @param type
     * @return
     */
    List<RainfallWarningStatistics> selectRainfallWarningStatistics(String begin, String end, String county, String type,String diseaterClass);
}
