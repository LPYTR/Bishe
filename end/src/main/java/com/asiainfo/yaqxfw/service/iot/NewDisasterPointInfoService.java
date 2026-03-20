package com.asiainfo.yaqxfw.service.iot;

import com.asiainfo.yaqxfw.entity.DisasterPointInfo;
import com.asiainfo.yaqxfw.entity.NewDisasterPointInfo;
import com.asiainfo.yaqxfw.util.AjaxResult;
import com.baomidou.mybatisplus.extension.service.IService;

public interface NewDisasterPointInfoService extends IService<NewDisasterPointInfo> {

    AjaxResult list(Integer pageNum, Integer pageSize, String city, String county, String town, String type, String condition, String content);

    AjaxResult add(NewDisasterPointInfo newDisasterPointInfo);

    AjaxResult selectResponsiblePerson(String sid, String type);

    AjaxResult del(Integer id);

    AjaxResult modify(NewDisasterPointInfo newDisasterPointInfo);

    AjaxResult selectPerson(String county, String town, String type);
}
