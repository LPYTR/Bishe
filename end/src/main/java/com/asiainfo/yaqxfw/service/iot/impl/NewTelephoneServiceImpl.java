package com.asiainfo.yaqxfw.service.iot.impl;

import cn.hutool.json.JSONObject;
import com.alibaba.excel.EasyExcel;
import com.asiainfo.yaqxfw.Exception.UserNotFoundException;
import com.asiainfo.yaqxfw.constants.Constants;
import com.asiainfo.yaqxfw.entity.Telephone;
import com.asiainfo.yaqxfw.entity.WebUser;
import com.asiainfo.yaqxfw.mapper.TelephoneMapper;
import com.asiainfo.yaqxfw.mapper.TownMapper;
import com.asiainfo.yaqxfw.mapper.WebUserMapper;
import com.asiainfo.yaqxfw.mapper.iot.NewTelephoneMapper;
import com.asiainfo.yaqxfw.service.ITelephoneService;
import com.asiainfo.yaqxfw.service.iot.NewTelephoneService;
import com.asiainfo.yaqxfw.util.AjaxResult;
import com.asiainfo.yaqxfw.util.StringUtils;
import com.asiainfo.yaqxfw.util.TokenProvider;
import com.asiainfo.yaqxfw.util.excel.TelEasyExcelUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author GZX
 * @since 2024-08-19
 */
@Service
public class NewTelephoneServiceImpl extends ServiceImpl<NewTelephoneMapper, Telephone> implements NewTelephoneService {

    @Resource
    private WebUserMapper webUserMapper;

    @Autowired
    private TelephoneMapper telephoneMapper;

    @Resource
    private TownMapper townMapper;

    @Autowired
    private TokenProvider tokenProvider;

    // 市级管理员
    public static final String CITY_MANAGER = "雅安";
    // 地质灾害管理员geology
    public static final String GEOLOGY = "地质灾害";

    // 山洪灾害管理员mountain torrents
    public static final String MOUNTAIN_TORRENTS = "山洪灾害";

    //

    /**
     * 通过用户名获取用户
     *
     * @param username
     * @return
     */
    @Override
    public WebUser getWebUserByUsername(String username) {

        QueryWrapper<WebUser> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", username);
        WebUser webUser = webUserMapper.selectOne(queryWrapper);
        if (webUser == null) {
            log.error("用户登录失败，用户信息未找到");
            throw new UserNotFoundException("用户登录失败：匹配不到用户名", 500);
        }
        return webUser;
    }


    /**
     * 查询用户，可根据以下条件进行判断，可传入也可不传入
     *
     * @param telephoneNumber
     * @param name
     * @param city
     * @param county
     * @param town
     * @return
     */
    @Override
    public AjaxResult list(Integer pageNum,
                           Integer pageSize,
                           String telephoneNumber,
                           String name,
                           String city,
                           String county,
                           String town,
                           String type, String rainforcastConfirmType, String productConfirmType) {

        if (pageNum == null || pageSize == null) {
            return AjaxResult.error("pageNum或pageSize不能为空");
        }
        // 获取管理员级别
        WebUser webUser = tokenProvider.getWebUser();
        String subWebUserCounty = webUser.getCounty().trim();
        // 获取管理员类型
        String managerType = webUser.getType().trim();

        if (subWebUserCounty.length() >= 3) {
            subWebUserCounty = subWebUserCounty.substring(0, subWebUserCounty.length() - 1);
        }
        // 构造查询条件
        QueryWrapper<Telephone> queryWrapper = new QueryWrapper<Telephone>();
        //不查询测试号码
        queryWrapper.ne("slevel", "0");
        if (StringUtils.isNotEmpty(type)) {
            queryWrapper.eq("type", type);
        } else {
            if (managerType.equals(MOUNTAIN_TORRENTS)) {
                String[] nams = {"山洪灾害", "山洪降水短临"};
                queryWrapper.in("type", nams);
            } else if (managerType.equals(GEOLOGY)) {
                String[] nams = {"地质灾害", "地灾降水短临"};
                queryWrapper.in("type", nams);
            } else {
                queryWrapper.like("type", managerType);
            }
        }
        // 表示是非市级管理员
        if (!webUser.getCounty().trim().equals(CITY_MANAGER)) {
            queryWrapper.like("county", subWebUserCounty);
        }
        if (StringUtils.isNotEmpty(telephoneNumber)) {
            queryWrapper.like("tel", telephoneNumber);
        }
        if (StringUtils.isNotEmpty(name)) {
            queryWrapper.like("name", name);
        }
        if (StringUtils.isNotEmpty(city)) {
            queryWrapper.eq("city", city);
        }
        if (StringUtils.isNotEmpty(town)) {
            queryWrapper.like("town", town);
        }
        if (StringUtils.isNotEmpty(county) && county.indexOf("经开") < 0) {
            // 县筛选条件
            if (county.length() >= 3) {
                queryWrapper.and(wrapper -> {
                    wrapper.like("product", county.substring(0, county.length() - 1))
                            .or().like("product", "所有县");
                });
            } else {
                queryWrapper.and(wrapper -> {
                    wrapper.like("product", county)
                            .or().like("product", "所有县");
                });
            }

        }
        //增加查询条件
        //是否接收雨量告警
        if (StringUtils.isNotBlank(rainforcastConfirmType)) {
            queryWrapper.eq("rainforcast_confirm", Boolean.valueOf(rainforcastConfirmType));
        }
        //短信是否回执
        if (StringUtils.isNotBlank(productConfirmType)) {
            queryWrapper.eq("product_confirm", Boolean.valueOf(productConfirmType));
        }

        // 分页
        PageHelper.startPage(pageNum, pageSize);
        List<Telephone> list = telephoneMapper.selectList(queryWrapper);
        for (Telephone t : list) {
            if (t.getEditTime() != null && t.getEditTime() != "") {
                t.setEditTime(t.getEditTime().replace(".0", ""));
            }
        }
        PageInfo<Telephone> telephonePageInfo = new PageInfo<>(list);
        return AjaxResult.success().put("data", telephonePageInfo);
    }

    /**
     * 设置用户权限
     *
     * @param telephoneNumber
     * @param permissions
     * @return
     */
    @Override
    public AjaxResult setUserPermissions(String telephoneNumber, Integer permissions) {
        if (StringUtils.isEmpty(telephoneNumber)) {
            return AjaxResult.error("telephoneNumber参数为空");
        }
        if (permissions == null) {
            return AjaxResult.error("permissions参数为空");
        }
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("tel", telephoneNumber);
        Telephone telephone = telephoneMapper.selectOne(queryWrapper);
        if (telephone == null) {
            return AjaxResult.error("未找到该用户");
        }
        telephone.setSlevel(permissions);
        if (telephoneMapper.updateById(telephone) == Constants.OPERATION_FAIL) {
            return AjaxResult.error("权限修改失败");
        }
        return AjaxResult.success();

    }

    /**
     * 新增用户
     *
     * @param telephone
     * @return
     */
    @Override
    public AjaxResult addUser(Telephone telephone) {
        // 参数校验
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(telephone.checkTel())
                .append(telephone.checkName())
                .append(telephone.checkProvince())
                .append(telephone.checkCity())
                .append(telephone.checkCounty())
                .append(telephone.checkTown())
                .append(telephone.checkFeatrueLabel())
                .append(telephone.checkDuty())
                .append(telephone.checkOldPhone())
                .append(telephone.checkRainforcastConfirm())
                .append(telephone.checkSlevel())
                .append(telephone.checkType())
                .append(telephone.checkSgroup())
                .append(telephone.checkProductConfirm());
        // 参数不合法
        if (StringUtils.isNotEmpty(stringBuilder.toString())) {
            return AjaxResult.error(stringBuilder.toString());
        }
        /*//地灾降水短临的统计：telephone中type=’地灾降水短临’ 更改为 （type=’地质灾害’  and rainforcast_confirm=’1’）
        //山洪降水短临的统计：telephone中type=’山洪降水短临’ 更改为 （type=’山洪灾害’  and rainforcast_confirm=’1’）
        //productConfirm与rainforcastConfirm始终保持一致 productConfirm
        telephone.setProductConfirm(telephone.getRainforcastConfirm());
        if (telephone.getType().equals("地质灾害") && telephone.getRainforcastConfirm()) {
            telephone.setType("地灾降水短临");
        }
        if (telephone.getType().equals("山洪灾害") && telephone.getRainforcastConfirm()) {
            telephone.setType("山洪降水短临");
        }*/
        QueryWrapper<Telephone> telephoneQueryWrapper = new QueryWrapper<>();
        telephoneQueryWrapper.eq("tel", telephone.getTel());
        telephoneQueryWrapper.eq("type", telephone.getType());
        if (telephoneMapper.exists(telephoneQueryWrapper)) {
            return AjaxResult.error("该号码已经存在");
        }
        telephone.setLastServiceTime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        telephone.setServiceCount(0);
        telephone.setEditTime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        if (telephoneMapper.insert(telephone) == Constants.OPERATION_FAIL) {
            return AjaxResult.error("增加用户失败，请检查后台");
        }
        return AjaxResult.success();
    }

    /**
     * 修改用户信息
     *
     * @param telephone
     * @return
     */
    @Override
    public AjaxResult modifyUserInfo(Telephone telephone, String phone, String oldeType) {
        // 参数校验
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(telephone.checkTel())
                .append(telephone.checkName())
                .append(telephone.checkProvince())
                .append(telephone.checkCity())
                .append(telephone.checkCounty())
                .append(telephone.checkTown())
                .append(telephone.checkFeatrueLabel())
                .append(telephone.checkDuty())
                .append(telephone.checkOldPhone())
                .append(telephone.checkRainforcastConfirm())
                .append(telephone.checkSlevel())
                .append(telephone.checkType())
                .append(telephone.checkSgroup());
        if (StringUtils.isNotEmpty(stringBuilder)) {
            return AjaxResult.error(stringBuilder.toString());
        }

        /*if (telephone.getType().equals("地质灾害") && telephone.getRainforcastConfirm()) {
            telephone.setType("地灾降水短临");
        }
        if (telephone.getType().equals("地灾降水短临") && !telephone.getRainforcastConfirm()) {
            telephone.setType("地质灾害");
        }

        if (telephone.getType().equals("山洪灾害") && telephone.getRainforcastConfirm()) {
            telephone.setType("山洪降水短临");
        }
        if (telephone.getType().equals("山洪降水短临") && !telephone.getRainforcastConfirm()) {
            telephone.setType("山洪灾害");
        }*/

        QueryWrapper<Telephone> telephoneQuery = new QueryWrapper<>();
        telephoneQuery.eq("tel", telephone.getTel());
        telephoneQuery.eq("type", telephone.getType());
        System.out.println(telephone.getType());
        if (!telephone.getTel().equals(phone) || !telephone.getType().equals(oldeType)) {
            if (telephoneMapper.exists(telephoneQuery)) {
                return AjaxResult.error("该号码已经存在");
            }
        }
        // 设置修改时间为当前时间
        telephone.setEditTime(new SimpleDateFormat("yyyy-MM-dd HH:mm").format(new Date()));
        if (telephoneMapper.updates(telephone, phone, oldeType) == Constants.OPERATION_FAIL) {
            return AjaxResult.error("修改用户信息失败，请检查后台");
        }
        return AjaxResult.success();
    }

    /**
     * 删除用户
     *
     * @param tel
     * @return
     */
    @Override
    public AjaxResult delUser(String tel, String type) {
        if (StringUtils.isEmpty(tel)) {
            return AjaxResult.error("电话号码不能为空");
        }
        if (StringUtils.isEmpty(type)) {
            return AjaxResult.error("用户类型不为空");
        }
        QueryWrapper<Telephone> telephoneQueryWrapper = new QueryWrapper<>();
        telephoneQueryWrapper.eq("type", type);
        telephoneQueryWrapper.eq("tel", tel);
        if (telephoneMapper.delete(telephoneQueryWrapper) == Constants.OPERATION_FAIL) {
            return AjaxResult.error("删除用户数据失败");
        }
        return AjaxResult.success();
    }

    /**
     * 从excel表中导入数据到数据库
     *
     * @param multipartFile
     * @return
     * @throws IOException
     */
    @Override
    public void importUsers(MultipartFile multipartFile, HttpServletResponse response) {
        // 导入数据只能导入自己管理的地方
        WebUser webUser = tokenProvider.getWebUser();
        // 获取管理员级别
        String webUserCounty = webUser.getCounty().trim();
        // 获取管理员类型
        String webUserType = webUser.getType().trim();
        // 创建列表用于记录导入的数据
        List<Telephone> importList = new ArrayList<>();
        FileOutputStream fileOutputStream = null;
        TelEasyExcelUtil telEasyExcelUtil = null;
        try {
            telEasyExcelUtil = new TelEasyExcelUtil(webUser, telephoneMapper);
            EasyExcel.read(multipartFile.getInputStream(), Telephone.class, telEasyExcelUtil).sheet().doRead();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                PrintWriter writer = response.getWriter();
                JSONObject jsonObject = new JSONObject();
                jsonObject.putAll(telEasyExcelUtil.hashMap);
                response.setCharacterEncoding("utf-8");
                response.setContentType("application/json");
                response.setHeader("Content-Type", "text/html");
                writer.write(jsonObject.toString());
                writer.close();
                if (telEasyExcelUtil.cuow.size() > 0) {
                    File file = new File(System.getProperty("user.dir") + System.getProperty("file.separator") + "用户导入异常信息.xlsx");
                    fileOutputStream = new FileOutputStream(file);
                    EasyExcel.write(fileOutputStream, Telephone.class).autoCloseStream(Boolean.FALSE).sheet("模板")
                            .doWrite(telEasyExcelUtil.cuow);
                }
            } catch (IOException e) {
                e.printStackTrace();
            } finally {
                try {
                    if (fileOutputStream != null) {
                        fileOutputStream.flush();
                        fileOutputStream.close();
                    }
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }

            }
        }
    }

    /**
     * 通过电话号码找到其他的Telephone
     *
     * @param tel
     * @return
     */
    @Override
    public List<Telephone> getPhones(String tel) {
        // 构造查询条件
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("tel", tel);
        return telephoneMapper.selectList(queryWrapper);
    }

    /**
     * 提供灾难类型下拉列表
     *
     * @return
     */
    @Override
    public AjaxResult getType() {
        String managerType = tokenProvider.getWebUser().getType().trim();
        List<String> list = new ArrayList<>();
        if (managerType.equals(MOUNTAIN_TORRENTS)) {
            list.add("山洪灾害");
            //list.add("山洪降水短临");
        } else if (managerType.equals(GEOLOGY)) {
            list.add("地质灾害");
            //list.add("地灾降水短临");
        } else {
            list.add(managerType);
        }
        return AjaxResult.success().put("data", list);
    }

    /**
     * 获取sgroup下拉列表
     *
     * @return
     */
    @Override
    public AjaxResult getTypeOfSgroup() {
        return AjaxResult.success().put("data", telephoneMapper.getTypeOfSgroup());
    }

    /**
     * 获取产品地区
     *
     * @return
     */
    @Override
    public AjaxResult getProductZone() {
        return AjaxResult.success().put("data", townMapper.getProductZone());
    }

    @Override
    public AjaxResult allDeleteList(List<Telephone> telephoneslist) {
        try {
            for (Telephone telephone : telephoneslist) {
                QueryWrapper<Telephone> wrapper = new QueryWrapper<>();
                wrapper.eq("type", telephone.getType());
                wrapper.eq("tel", telephone.getTel());
                telephoneMapper.delete(wrapper);
            }
        } catch (Exception e) {
            return AjaxResult.error(e.getMessage());
        }
        return AjaxResult.success("删除成功！");
    }
}
