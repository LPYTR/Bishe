package com.asiainfo.yaqxfw.service.iot;

import com.asiainfo.yaqxfw.entity.iot.Kepu;
import com.asiainfo.yaqxfw.entity.iot.KepuList;

import java.util.List;


public interface KepuService {

    List<KepuList> getList(String code);

    Kepu getById(int id);
}
