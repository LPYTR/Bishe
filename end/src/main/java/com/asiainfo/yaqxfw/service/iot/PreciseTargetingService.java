package com.asiainfo.yaqxfw.service.iot;

import com.asiainfo.yaqxfw.entity.iot.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface PreciseTargetingService {

    PageResult rainOfGeologyList(String county, String town, String type,String diseaterClass, PageQuery pageQuery,Boolean isTravel);

    List<HazardContact> HazardContactList(String disasterId,String type);

    PageResult selectRainfallWarningStatistics(QueryStatisticsDto queryStatisticsDto);
}
