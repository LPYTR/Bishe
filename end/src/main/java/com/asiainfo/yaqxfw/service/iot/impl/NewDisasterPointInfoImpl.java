package com.asiainfo.yaqxfw.service.iot.impl;

import com.asiainfo.yaqxfw.constants.Constants;
import com.asiainfo.yaqxfw.entity.DisasterPointInfo;
import com.asiainfo.yaqxfw.entity.NewDisasterPointInfo;
import com.asiainfo.yaqxfw.entity.TelSid;
import com.asiainfo.yaqxfw.entity.Telephone;
import com.asiainfo.yaqxfw.mapper.DisasterPointInfoMapper;
import com.asiainfo.yaqxfw.mapper.TelSidMapper;
import com.asiainfo.yaqxfw.mapper.TelephoneMapper;
import com.asiainfo.yaqxfw.mapper.iot.NewDisasterPointInfoMapper;
import com.asiainfo.yaqxfw.service.iot.NewDisasterPointInfoService;
import com.asiainfo.yaqxfw.util.AjaxResult;
import com.asiainfo.yaqxfw.util.StringUtils;
import com.asiainfo.yaqxfw.util.TokenProvider;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@Service
public class NewDisasterPointInfoImpl extends ServiceImpl<NewDisasterPointInfoMapper, NewDisasterPointInfo> implements NewDisasterPointInfoService {


    @Autowired
    private TokenProvider tokenProvider;

    @Autowired
    private NewDisasterPointInfoMapper newDisasterPointInfoMapper;

    @Autowired
    private TelSidMapper telSidMapper;

    @Autowired
    private TelephoneMapper telephoneMapper;

    private static final String CITY_MANAGER = "雅安";

    //分页查询灾害隐患点列表
    @Override
    public AjaxResult list(Integer pageNum, Integer pageSize, String city, String county, String town, String type, String condition, String content) {
        // 判断分页参数是否传入
        if (pageNum == null || pageSize == null) {
            return AjaxResult.error("pageNum或pageSize错误");
        }

        // 构造查询条件，参数存在则加入判断条件
        QueryWrapper<NewDisasterPointInfo> queryWrapper = new QueryWrapper<>();

        // 获取的权限
        String managerType = tokenProvider.getWebUser().getType().trim();
        String currentWebUserCounty = tokenProvider.getWebUser().getCounty().trim();
        String subWebUserCounty = currentWebUserCounty;
        if (subWebUserCounty.length() >= 3) {
            subWebUserCounty = subWebUserCounty.substring(0, subWebUserCounty.length() - 1);
        }
        queryWrapper.like("type", managerType);
        // 若不是市级管理员，只能看见本县的
        if (!currentWebUserCounty.equals(CITY_MANAGER)) {
            queryWrapper.like("county", subWebUserCounty);
        }
//        if(StringUtils.isNotEmpty(type)){
//            queryWrapper.eq("type",type.trim());
//        }
        if (StringUtils.isNotEmpty(city)) {
            // 市筛选条件
            queryWrapper.eq("city", city);
        }

        // 隐患点名称模糊查询
        if (StringUtils.isNotEmpty(condition)) {
            if (condition.equals("乡镇")) {
                condition = "town";
            }else if (condition.equals("隐患点名字") || condition.equals("危险区名字")) {
                condition = "dsname";
            }else if (condition.equals("编号")) {
                condition = "dsid";
            }
            queryWrapper.like(condition, content);
        }
        if (StringUtils.isNotEmpty(type) && !type.equals("全部类型")) {
            queryWrapper.eq("class", type.trim());
        }
        if (StringUtils.isNotEmpty(county)) {
            // 县筛选条件
            if (county.length() >= 3) {
                queryWrapper.like("county", county.substring(0, county.length() - 1));
            } else {
                queryWrapper.like("county", county);
            }

        }
        if (StringUtils.isNotEmpty(town)) {
            // 乡镇查询条件
            queryWrapper.like("town", town);
        }
        // 分页查询
        PageHelper.startPage(pageNum, pageSize);
        List<NewDisasterPointInfo> newDisasterPointInfos = newDisasterPointInfoMapper.selectList(queryWrapper);
        for (NewDisasterPointInfo d : newDisasterPointInfos) {
            if (d.getEditTime() != null && d.getEditTime() != "") {
                d.setEditTime(d.getEditTime().replace(".0", ""));
            }
        }
        PageInfo<NewDisasterPointInfo> newDisasterPointInfoPageInfo = new PageInfo<>(newDisasterPointInfos);
        return AjaxResult.success().put("data", newDisasterPointInfoPageInfo);
    }

    @Override
    public AjaxResult add(NewDisasterPointInfo newDisasterPointInfo) {
        DisasterPointInfo disasterPointInfoIdMax = newDisasterPointInfoMapper.selectIdMax();
        QueryWrapper<NewDisasterPointInfo> wrapper = new QueryWrapper<>();
        wrapper.eq("dsid", newDisasterPointInfo.getDsid().trim());
        if (newDisasterPointInfoMapper.exists(wrapper)) {
            return AjaxResult.error("当前编号已经存在");
        }
        // 注意这里int类型的整数长度只支持10位，使用int进行转换会报错
        newDisasterPointInfo.setDsid(newDisasterPointInfo.getDsid().trim());
        // 参数校验
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(newDisasterPointInfo.checkClazz())
                .append(newDisasterPointInfo.checkDsname())
                .append(newDisasterPointInfo.checkLon())
                .append(newDisasterPointInfo.checkLat())
                .append(newDisasterPointInfo.checkProvince())
                .append(newDisasterPointInfo.checkCity())
                .append(newDisasterPointInfo.checkCounty())
                .append(newDisasterPointInfo.checkTown())
                .append(newDisasterPointInfo.checkType());
        // 参数不合法
        if (StringUtils.isNotEmpty(stringBuilder.toString())) {
            return AjaxResult.error(stringBuilder.toString());
        }
        newDisasterPointInfo.setEditTime(new SimpleDateFormat("yyyy-MM-dd HH:mm").format(new Date()));
        // 与用户配置进行绑定
        List<String> telephones = newDisasterPointInfo.getTelephones();
        for (String telephone : telephones) {
            telSidMapper.add(telephone, newDisasterPointInfo.getDsid());
        }
        // 找到tel_sid表中id最大的数据
        return newDisasterPointInfoMapper.newInsert(newDisasterPointInfo) != Constants.OPERATION_FAIL ? AjaxResult.success() : AjaxResult.error("数据入库失败，请检查后台");
    }

    @Override
    public AjaxResult selectResponsiblePerson(String sid, String type) {
        // 构造查询条件
        return AjaxResult.success().put("data", telephoneMapper.getTelephoesNew(sid, type));
    }

    /**
     * 删除隐患点和灾害点
     *
     * @param id
     * @return
     */
    @Override
    @Transactional
    public AjaxResult del(Integer id) {
        if (id == null) {
            return AjaxResult.error("未传入id");
        }
        NewDisasterPointInfo newDisasterPointInfo = newDisasterPointInfoMapper.selectById(id);
        if (newDisasterPointInfo == null) {
            return AjaxResult.error("未找到该id的数据");
        }
        QueryWrapper<TelSid> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("sid", newDisasterPointInfo.getDsid());
        // 删除tel_sid表中的数据
        telSidMapper.delete(queryWrapper);
        return newDisasterPointInfoMapper.deleteById(id) != Constants.OPERATION_FAIL ? AjaxResult.success() : AjaxResult.error("删除数据失败，请检查后台");
    }

    /**
     * 修改灾害点或隐患点信息
     *
     * @param newDisasterPointInfo
     * @return
     */
    @Override
    @Transactional
    public AjaxResult modify(NewDisasterPointInfo newDisasterPointInfo) {
        if (newDisasterPointInfo == null) {
            return AjaxResult.error("未传入参数对象");
        }
        // 参数校验
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(newDisasterPointInfo.checkId())
                .append(newDisasterPointInfo.checkClazz())
                .append(newDisasterPointInfo.checkDsname())
                .append(newDisasterPointInfo.checkLon())
                .append(newDisasterPointInfo.checkLat())
                .append(newDisasterPointInfo.checkProvince())
                .append(newDisasterPointInfo.checkCity())
                .append(newDisasterPointInfo.checkCounty())
                .append(newDisasterPointInfo.checkTown())
                .append(newDisasterPointInfo.checkType());
        // 参数不合法
        if (StringUtils.isNotEmpty(stringBuilder.toString())) {
            return AjaxResult.error(stringBuilder.toString());
        }
        // 设置修改时间为现在时间
        newDisasterPointInfo.setEditTime(new SimpleDateFormat("YYYY-MM-dd HH:mm:ss").format(new Date()));
        // 通过sid找到对应信息，并进行修改
        QueryWrapper<TelSid> telSidQueryWrapper = new QueryWrapper<>();
        telSidQueryWrapper.eq("sid", newDisasterPointInfo.getDsid());
        List<TelSid> telSids = telSidMapper.selectList(telSidQueryWrapper);
        List<String> telephones = newDisasterPointInfo.getTelephones();
        if (telephones.size() < telSids.size()) {
            int j = 0;
            for (int i = 0; i < telephones.size(); i++) {
                telSids.get(j).setTel(telephones.get(i));
                telSidMapper.updateById(telSids.get(j));
                j++;
            }
            for (; j < telSids.size(); j++) {
                telSidMapper.deleteById(telSids.get(j));
            }
        }else {
            int j = 0;
            for (int i = 0; i < telSids.size(); i++) {
                telSids.get((i)).setTel(telephones.get(j));
                telSidMapper.updateById(telSids.get(i));
                j++;
            }
            for (; j < telephones.size(); j++) {
                telSidMapper.add(telephones.get(j), newDisasterPointInfo.getDsid());
            }
        }
        return newDisasterPointInfoMapper.updateById(newDisasterPointInfo) != Constants.OPERATION_FAIL ? AjaxResult.success() : AjaxResult.error("数据更新失败，请检查后台");
    }

    @Override
    public AjaxResult selectPerson(String county, String town, String type) {
        List<Telephone> list = newDisasterPointInfoMapper.selectPerson(county, town, type);
        return AjaxResult.success().put("data", list);
    }
}
