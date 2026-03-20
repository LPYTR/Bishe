package com.asiainfo.yaqxfw.entity.iot;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * @author Shi
 * @version 1.0
 * @description: 查询告警产品发送统计参数
 * @date 2024/7/7 14:15
 */
@Data
@AllArgsConstructor
public class QueryStatisticsDto {
    private String begin;
    private String end;
    private String county;
    private String type;
    private PageQuery pageQuery;
    private String diseaterClass;
}
