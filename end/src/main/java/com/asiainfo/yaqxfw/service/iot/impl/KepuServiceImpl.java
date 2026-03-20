package com.asiainfo.yaqxfw.service.iot.impl;

import com.asiainfo.yaqxfw.entity.iot.Kepu;
import com.asiainfo.yaqxfw.entity.iot.KepuList;
import com.asiainfo.yaqxfw.mapper.iot.KepuMapper;
import com.asiainfo.yaqxfw.service.iot.KepuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class KepuServiceImpl implements KepuService {

    @Autowired
    private KepuMapper kepuMapper;

    @Override
    public List<KepuList> getList(String code) {
        List<KepuList> list = kepuMapper.getList(code);
        return list;
    }

    @Override
    public Kepu getById(int id) {
        kepuMapper.add(id);
        Kepu res = kepuMapper.getById(id);
        return res;
    }
}
