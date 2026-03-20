package com.asiainfo.yaqxfw.service;

import com.asiainfo.yaqxfw.entity.DisasterPointInfo;
import com.asiainfo.yaqxfw.util.AjaxResult;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import io.swagger.models.auth.In;
import org.apache.ibatis.annotations.Param;
import org.aspectj.weaver.loadtime.Aj;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author LinPeng
 * @since 2022-08-12
 */
public interface IDisasterPointInfoService extends IService<DisasterPointInfo> {
    // 新运营端
    AjaxResult list(Integer pageNum, Integer pageSize,String city, String county, String town,String dsname,String type);
    AjaxResult add(DisasterPointInfo disasterPointInfo);
    AjaxResult modify(DisasterPointInfo disasterPointInfo);
    AjaxResult del(Integer id);
    void importDisasterPointInfo(DisasterPointInfo disasterPointInfo, QueryWrapper<DisasterPointInfo> queryWrapper,Integer type);
    AjaxResult selectResponsiblePerson(DisasterPointInfo disasterPointInfo);
    AjaxResult modifyResponsiblePerson(String tel,String dsid,Integer operationType);

    // 小程序端
    AjaxResult listOfMobile(String county,String town,String type);

    // 防灾责任人
    AjaxResult disasterPointInfoPersons(String sid);

    // 地灾山洪预警展示
    AjaxResult listDisasterEarlyWarning(String county, String town, String type,String smsSendTime,String confirmTime);

    // 类型清单
    AjaxResult listTypes();

    AjaxResult selectResponsible(DisasterPointInfo disasterPointInfo);

    AjaxResult allDeleteList(List<DisasterPointInfo> disasterPointInfoList);
}
