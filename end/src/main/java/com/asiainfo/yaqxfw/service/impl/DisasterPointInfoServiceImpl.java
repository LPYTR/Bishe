package com.asiainfo.yaqxfw.service.impl;

import com.asiainfo.yaqxfw.constants.Constants;
import com.asiainfo.yaqxfw.entity.*;
import com.asiainfo.yaqxfw.mapper.DisasterPointInfoMapper;
import com.asiainfo.yaqxfw.mapper.TelSidMapper;
import com.asiainfo.yaqxfw.mapper.TelephoneMapper;
import com.asiainfo.yaqxfw.service.IDisasterPointInfoService;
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

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;


/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author LinPeng
 * @since 2022-08-12
 */
@Service
public class DisasterPointInfoServiceImpl extends ServiceImpl<DisasterPointInfoMapper, DisasterPointInfo> implements IDisasterPointInfoService {


    @Autowired
    private DisasterPointInfoMapper disasterPointInfoMapper;

    @Autowired
    private TelSidMapper telSidMapper;
    @Autowired
    private TelephoneMapper telephoneMapper;

    @Autowired
    private TokenProvider tokenProvider;
    // 表示地质灾害标识
    private static final int GEOLOGIC_HAZARD = 1;
    // 表示隐患点标识
    private static final int HIDDEN_DANGER_POINT = 2;

    // 地质灾害
    private static final String DISASTER = "地质灾害";
    // 隐患点
    private static final String HIDDEN_POINT = "隐患点";

    // 市级用户
    private static final String CITY_MANAGER = "雅安";

    /**
     * 地质灾害点和隐患点分页查询
     *
     * @param pageNum
     * @param pageSize
     * @param city
     * @param county
     * @param town
     * @param type
     * @return
     */
    @Override
    public AjaxResult list(Integer pageNum, Integer pageSize, String city, String county, String town, String dsname, String type) {
        // 判断分页参数是否传入
        if (pageNum == null || pageSize == null) {
            return AjaxResult.error("pageNum或pageSize错误");
        }

        // 构造查询条件，参数存在则加入判断条件
        QueryWrapper<DisasterPointInfo> queryWrapper = new QueryWrapper<>();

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
        if (StringUtils.isNotEmpty(dsname)) {
            queryWrapper.like("dsname", dsname.trim());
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
        List<DisasterPointInfo> disasterPointInfos = disasterPointInfoMapper.selectList(queryWrapper);
        for (DisasterPointInfo d : disasterPointInfos) {
            if (d.getEditTime() != null && d.getEditTime() != "") {
                d.setEditTime(d.getEditTime().replace(".0", ""));
            }
        }
        PageInfo<DisasterPointInfo> disasterPointInfoPageInfo = new PageInfo<>(disasterPointInfos);
        return AjaxResult.success().put("data", disasterPointInfoPageInfo);
    }

    /**
     * 增加灾害点或者隐患点
     *
     * @param disasterPointInfo
     * @return
     */
    @Override
    @Transactional
    public AjaxResult add(DisasterPointInfo disasterPointInfo) {
        DisasterPointInfo disasterPointInfoIdMax = disasterPointInfoMapper.selectIdMax();
        QueryWrapper<DisasterPointInfo> wrapper = new QueryWrapper<>();
        wrapper.eq("dsid", disasterPointInfo.getDsid().trim());
        if (disasterPointInfoMapper.exists(wrapper)) {
            return AjaxResult.error("当前编号已经存在");
        }
        // 注意这里int类型的整数长度只支持10位，使用int进行转换会报错
        disasterPointInfo.setDsid(disasterPointInfo.getDsid().trim());
        // 参数校验
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(disasterPointInfo.checkClazz())
                .append(disasterPointInfo.checkDsname())
                .append(disasterPointInfo.checkLon())
                .append(disasterPointInfo.checkLat())
                .append(disasterPointInfo.checkProvince())
                .append(disasterPointInfo.checkCity())
                .append(disasterPointInfo.checkCounty())
                .append(disasterPointInfo.checkTown())
                .append(disasterPointInfo.checkType());
        // 参数不合法
        if (StringUtils.isNotEmpty(stringBuilder.toString())) {
            return AjaxResult.error(stringBuilder.toString());
        }
        disasterPointInfo.setEditTime(new SimpleDateFormat("yyyy-MM-dd HH:mm").format(new Date()));
        // 与用户配置进行绑定
        // 找到tel_sid表中id最大的数据
        return disasterPointInfoMapper.newInsert(disasterPointInfo) != Constants.OPERATION_FAIL ? AjaxResult.success() : AjaxResult.error("数据入库失败，请检查后台");
    }

    /**
     * 修改灾害点或隐患点信息
     *
     * @param disasterPointInfo
     * @return
     */
    @Override
    @Transactional
    public AjaxResult modify(DisasterPointInfo disasterPointInfo) {
        if (disasterPointInfo == null) {
            return AjaxResult.error("未传入参数对象");
        }
        // 参数校验
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(disasterPointInfo.checkId())
                .append(disasterPointInfo.checkClazz())
                .append(disasterPointInfo.checkDsname())
                .append(disasterPointInfo.checkLon())
                .append(disasterPointInfo.checkLat())
                .append(disasterPointInfo.checkProvince())
                .append(disasterPointInfo.checkCity())
                .append(disasterPointInfo.checkCounty())
                .append(disasterPointInfo.checkTown())
                .append(disasterPointInfo.checkType());
        // 参数不合法
        if (StringUtils.isNotEmpty(stringBuilder.toString())) {
            return AjaxResult.error(stringBuilder.toString());
        }
        // 设置修改时间为现在时间
        disasterPointInfo.setEditTime(new SimpleDateFormat("YYYY-MM-dd HH:mm:ss").format(new Date()));
        // 通过sid找到对应信息，并进行修改
        QueryWrapper<TelSid> telSidQueryWrapper = new QueryWrapper<>();
        telSidQueryWrapper.eq("sid", disasterPointInfo.getDsid());
        List<TelSid> telSids = telSidMapper.selectList(telSidQueryWrapper);
        if (telSids == null) {
            return AjaxResult.error("未找到sid绑定的数据");
        }
        for (TelSid telSid : telSids) {
            telSid.setTel(disasterPointInfo.getTel());
            if (telSidMapper.updateById(telSid) == Constants.OPERATION_FAIL) {
                return AjaxResult.error("数据更新失败");
            }
        }
        return disasterPointInfoMapper.updateById(disasterPointInfo) != Constants.OPERATION_FAIL ? AjaxResult.success() : AjaxResult.error("数据更新失败，请检查后台");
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
        DisasterPointInfo disasterPointInfo = disasterPointInfoMapper.selectById(id);
        if (disasterPointInfo == null) {
            return AjaxResult.error("未找到该id的数据");
        }
        QueryWrapper<TelSid> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("sid", disasterPointInfo.getDsid());
        // 删除tel_sid表中的数据
        telSidMapper.delete(queryWrapper);
        return disasterPointInfoMapper.deleteById(id) != Constants.OPERATION_FAIL ? AjaxResult.success() : AjaxResult.error("删除数据失败，请检查后台");
    }

    /**
     * 灾害点或隐患点导入
     *
     * @return
     * @throws IOException
     */

    @Transactional(rollbackFor = Exception.class)
    public void importDisasterPointInfo(DisasterPointInfo disasterPointInfo, QueryWrapper<DisasterPointInfo> queryWrapper, Integer type) {
        if (type == 1) {
            disasterPointInfoMapper.update(disasterPointInfo, queryWrapper);
        } else {
            this.add(disasterPointInfo);
        }
        if (StringUtils.isNotEmpty(disasterPointInfo.getPersonLiable())) {
            QueryWrapper<TelSid> delet = new QueryWrapper<>();
            delet.eq("sid", disasterPointInfo.getDsid());
            telSidMapper.delete(delet);
            if (disasterPointInfo.getPersonLiable().indexOf("，") != -1) {
                disasterPointInfo.setPersonLiable(disasterPointInfo.getPersonLiable().replace("，", ","));
            }
            String[] split = disasterPointInfo.getPersonLiable().split(",");
            for (String tel : split) {
                disasterPointInfo.setTel(tel);
                if (disasterPointInfoMapper.isTelSid(disasterPointInfo) > 0) {
                    telSidMapper.inserts(new TelSid(telSidMapper.selectIdMax().getId() + 1, tel, disasterPointInfo.getDsid()));
                }
            }
        }
    }

    /**
     * 查询责任人
     *
     * @return
     */
    @Override
    public AjaxResult selectResponsiblePerson(DisasterPointInfo disasterPointInfo) {
        // 构造查询条件
        return AjaxResult.success().put("data", telephoneMapper.getTelephoes(disasterPointInfo, false));
    }

    /**
     * 责任人的增加修改删除
     *
     * @param tel
     * @param dsid
     * @param operationType
     * @return
     */
    @Override
    public AjaxResult modifyResponsiblePerson(String tel, String dsid, Integer operationType) {
        if (StringUtils.isEmpty(tel)) {
            return AjaxResult.error("责任人电话号码不能为空");
        }
        if (StringUtils.isEmpty(dsid)) {
            return AjaxResult.error("责任人dsid不能为空");
        }
        if (operationType == null) {
            return AjaxResult.error("操作类型不能为空");
        }
        // 判断操作类型
        switch (operationType) {
            // 1:增加操作
            case 1:
                return telSidMapper.inserts(new TelSid(telSidMapper.selectIdMax().getId() + 1, tel, dsid)) == Constants.OPERATION_FAIL ? AjaxResult.error("数据插入失败，请检查后台") : AjaxResult.success();

            // 2:删除操作
            case 2:
                // 构造删除条件
                QueryWrapper<TelSid> queryWrapper = new QueryWrapper<>();
                queryWrapper.eq("sid", dsid);
                queryWrapper.eq("tel", tel);
                return telSidMapper.delete(queryWrapper) == Constants.OPERATION_FAIL ? AjaxResult.error("删除失败") : AjaxResult.success();
        }
        return AjaxResult.success();
    }


    /**
     * 提供地质灾害隐患点降水实况和预报数据列表展示
     *
     * @param county
     * @param town
     * @param type
     * @return
     */
    @Override
    public AjaxResult listOfMobile(String county, String town, String type) {
        LoginUser loginUser = tokenProvider.getLoginUser();
        boolean isJKUser = StringUtils.isNotBlank(loginUser.getCounty()) && loginUser.getCounty().contains("经开");
        // 局部变量用于保存真正传入的county
        String countyReal = county;
        if (StringUtils.isEmpty(type)) {
            return AjaxResult.error("灾害类型必须传入");
        }
        if (isJKUser) {
            town = "永兴街道";
            countyReal = "";
        }
        List<RainOfGeology> rainOfGeologies = disasterPointInfoMapper.selectRainOfGeology(countyReal, town, type);
        return AjaxResult.success().put("data", rainOfGeologies);
    }

    /**
     * 找到防灾责任人
     *
     * @param sid
     * @return
     */
    @Override
    public AjaxResult disasterPointInfoPersons(String sid) {
        QueryWrapper<TelSid> queryWrapper = new QueryWrapper<>();
        if (StringUtils.isEmpty(sid)) {
            return AjaxResult.error("sid不能为空");
        }
        return AjaxResult.success().put("data", telSidMapper.selectList(queryWrapper));
    }

    /**
     * 灾害预警展示
     *
     * @param county
     * @param town
     * @param type
     * @return
     */
    @Override
    public AjaxResult listDisasterEarlyWarning(String county, String town, String type, String smsSendTime, String confirmTime) {
        // 真正传入的county
        String countyReal = county;
        if (StringUtils.isEmpty(type)) {
            return AjaxResult.error("灾害类型必须传入");
        }
        if (county.contains("经开")) {
            countyReal = "名山";
        }
        // 成功则返回数据
        return AjaxResult.success().put("data", disasterPointInfoMapper.selectDisasterEarlyWarning(countyReal, town, type, smsSendTime, confirmTime));
    }

    /**
     * 找出所有的类型
     *
     * @return
     */
    @Override
    public AjaxResult listTypes() {
        return AjaxResult.success().put("data", disasterPointInfoMapper.listTypes());
    }

    @Override
    public AjaxResult selectResponsible(DisasterPointInfo disasterPointInfo) {
        QueryWrapper<Telephone> telephoneQueryWrapper = new QueryWrapper<>();
        telephoneQueryWrapper.notExists("select 1 from tel_sid  where tel=telephone.tel and sid='" + disasterPointInfo.getDsid() + "'");
        telephoneQueryWrapper.like("city", disasterPointInfo.getCity());
        telephoneQueryWrapper.like("county", disasterPointInfo.getCounty().substring(0, 2));
        telephoneQueryWrapper.eq("type", disasterPointInfo.getType());

        if (StringUtils.isNotEmpty(disasterPointInfo.getTown())) {
            telephoneQueryWrapper.like("town", disasterPointInfo.getTown());
        }
        if (StringUtils.isNotEmpty(disasterPointInfo.getTel())) {
            telephoneQueryWrapper.like("tel", disasterPointInfo.getTel());
        }
        if (StringUtils.isNotEmpty(disasterPointInfo.getName())) {
            telephoneQueryWrapper.like("name", disasterPointInfo.getName());
        }


        return AjaxResult.success().put("data", telephoneMapper.selectList(telephoneQueryWrapper));
    }

    @Override
    public AjaxResult allDeleteList(List<DisasterPointInfo> disasterPointInfoList) {
        try {
            for (DisasterPointInfo disasterPointInfo : disasterPointInfoList) {
                QueryWrapper<TelSid> queryWrapper = new QueryWrapper<>();
                queryWrapper.eq("sid", disasterPointInfo.getDsid());
                // 删除tel_sid表中的数据
                telSidMapper.delete(queryWrapper);
                disasterPointInfoMapper.deleteById(disasterPointInfo.getId());
            }
        } catch (Exception e) {
            return AjaxResult.error(e.getMessage());
        }
        return AjaxResult.success("删除成功！");
    }

}
