package com.asiainfo.yaqxfw.controller;


import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.util.MapUtils;
import com.alibaba.fastjson.JSON;
import com.asiainfo.yaqxfw.annotation.Log;
import com.asiainfo.yaqxfw.entity.Telephone;
import com.asiainfo.yaqxfw.entity.WebUser;
import com.asiainfo.yaqxfw.mapper.TelephoneMapper;
import com.asiainfo.yaqxfw.service.ITelephoneService;
import com.asiainfo.yaqxfw.service.impl.TelephoneServiceImpl;
import com.asiainfo.yaqxfw.util.AjaxResult;
import com.asiainfo.yaqxfw.util.StringUtils;
import com.asiainfo.yaqxfw.util.TokenProvider;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

/**
 *
 * @author LinPeng
 * @since 2022-08-12
 */
@RestController
@RequestMapping("/telephone")
@Slf4j
public class TelephoneController {

    @Autowired
    private ITelephoneService telephoneService;

    @Autowired
    private TelephoneMapper telephoneMapper;
    @Autowired
    private TokenProvider tokenProvider;

    /**
     * 查询功能，可按手机号码、姓名、市县、乡镇、区域查询用户数据
     *
     * @param pageNum
     * @param pageSize
     * @param telephoneNumber
     * @param name
     * @param city
     * @param county
     * @param town
     * @return
     */
    @PostMapping("/list")
    @ResponseBody
    public AjaxResult list(@RequestParam("pageNum") Integer pageNum,
                           @RequestParam("pageSize") Integer pageSize,
                           @RequestParam(required = false, value = "telephoneNumber") String telephoneNumber,
                           @RequestParam(required = false, value = "name") String name,
                           @RequestParam(required = false, value = "city") String city,
                           @RequestParam(required = false, value = "county") String county,
                           @RequestParam(required = false, value = "town") String town,
                           @RequestParam(required = false, value = "type") String type,
                           @RequestParam(required = false, value = "rainforcastConfirmType") String rainforcastConfirmType,
                           @RequestParam(required = false, value = "productConfirmType") String productConfirmType) {
        log.info("查询用户列表");
        log.info(String.valueOf(pageNum));
        log.info(String.valueOf(pageSize));
        log.info(String.valueOf(telephoneNumber));
        log.info(String.valueOf(name));
        log.info(String.valueOf(city));
        log.info(String.valueOf(county));
        log.info(String.valueOf(town));
        log.info(String.valueOf(type));
        log.info(String.valueOf(rainforcastConfirmType));
        log.info(String.valueOf(productConfirmType));


        return telephoneService.list(pageNum, pageSize, telephoneNumber, name, city, county, town, type, rainforcastConfirmType, productConfirmType);
    }

    /**
     * 设置用户权限
     *
     * @param telephoneNumber
     * @param permissions
     * @return
     */
    @GetMapping("/setPermissions")
    @Log(operModule = "用户模块", operType = "设置用户权限")
    public AjaxResult setUserPermissions(@RequestParam("telephoneNumber") String telephoneNumber,
                                         @RequestParam("permissions") Integer permissions) {
        log.info("设置用户权限");
        return telephoneService.setUserPermissions(telephoneNumber, permissions);
    }

    /**
     * 新增用户
     *
     * @param telephone
     * @return
     */
    @PostMapping("/add")
    @ResponseBody
    @Log(operModule = "用户模块", operType = "新增用户")
    public AjaxResult addUser(Telephone telephone) {
        log.info("增加用户");
        return telephoneService.addUser(telephone);
    }

    /**
     * 修改用户信息
     *
     * @param telephone
     * @return
     */
    @PostMapping("/modify")
    @Log(operModule = "用户模块", operType = "修改用户信息")
    public AjaxResult modifyUserInfo(Telephone telephone, String phone, String oldeType) {
        log.info("修改用户信息");
        return telephoneService.modifyUserInfo(telephone, phone, oldeType);
    }

    /**
     * 删除用户
     *
     * @param telephone
     * @return
     */
    @GetMapping("/del")
    @Log(operModule = "用户模块", operType = "删除用户")
    public AjaxResult delUser(@RequestParam("telephone") String telephone, @RequestParam("type") String type) {
        log.info("删除用户");
        return telephoneService.delUser(telephone, type);
    }

    /**
     * 从excel表中导入用户数据，只能单个文件导入
     *
     * @return
     * @throws FileNotFoundException
     */
    @PostMapping("/importUsers")
    @Log(operModule = "用户模块", operType = "导入用户")
    public void importUsers(@RequestParam("multipartFile") MultipartFile multipartFile, HttpServletResponse response) throws IOException {
        log.info("导入用户");
        telephoneService.importUsers(multipartFile, response);
    }

    @PostMapping("/importResults")
    public void importResults(HttpServletResponse response) {
        File file = new File(System.getProperty("user.dir") + System.getProperty("file.separator") + "用户导入异常信息.xlsx");
        FileInputStream inputStream = null;
        ServletOutputStream outputStream = null;
        if (file.exists()) {
            try {
                byte[] bytes = new byte[1024];
                inputStream = new FileInputStream(file);
                outputStream = response.getOutputStream();
                int len = 0;
                while ((len = inputStream.read(bytes)) != -1) {
                    outputStream.write(bytes, 0, len);
                }
            } catch (IOException e) {
                throw new RuntimeException(e);
            } finally {
                try {
                    if (outputStream != null) {
                        outputStream.flush();
                        outputStream.close();
                    }
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
                try {
                    if (inputStream != null) {
                        inputStream.close();
                    }
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
                file.delete();
            }
        }
    }

    /**
     * 文件下载并且失败的时候返回json（默认失败了会返回一个有部分数据的Excel）
     *
     * @since 2.1.1
     */
    @GetMapping("/download")
    public void downloadFailedUsingJson(HttpServletResponse response,
                                        @RequestParam(value = "tel", required = false) String tel,
                                        @RequestParam(value = "name", required = false) String name,
                                        @RequestParam(value = "city", required = false) String city,
                                        @RequestParam(value = "county", required = false) String county,
                                        @RequestParam(value = "town", required = false) String town,
                                        @RequestParam(value = "type", required = false) String type,
                                        @RequestParam(value = "rainforcastConfirmType", required = false) String rainforcastConfirmType,
                                        @RequestParam(value = "productConfirmType", required = false) String productConfirmType) throws IOException {

        log.info("查询用户列表");
        log.info(String.valueOf(tel));
        log.info(String.valueOf(name));
        log.info(String.valueOf(city));
        log.info(String.valueOf(county));
        log.info(String.valueOf(town));
        log.info(String.valueOf(type));
        log.info(String.valueOf(rainforcastConfirmType));
        log.info(String.valueOf(productConfirmType));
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
            if (managerType.equals(TelephoneServiceImpl.MOUNTAIN_TORRENTS)) {
                String[] nams = {"山洪灾害", "山洪降水短临"};
                queryWrapper.in("type", nams);
            } else if (managerType.equals(TelephoneServiceImpl.GEOLOGY)) {
                String[] nams = {"地质灾害", "地灾降水短临"};
                queryWrapper.in("type", nams);
            } else {
                queryWrapper.like("type", managerType);
            }
        }
        // 表示是非市级管理员
        if (!webUser.getCounty().trim().equals(TelephoneServiceImpl.CITY_MANAGER)) {
            queryWrapper.like("county", subWebUserCounty);
        }
        if (StringUtils.isNotEmpty(tel)) {
            queryWrapper.like("tel", tel);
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
        //短信是否加热
        if (StringUtils.isNotBlank(productConfirmType)) {
            queryWrapper.eq("product_confirm", Boolean.valueOf(productConfirmType));
        }
        // 这里注意 有同学反应使用swagger 会导致各种问题，请直接用浏览器或者用postman
        try {
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            // 这里URLEncoder.encode可以防止中文乱码 当然和easyexcel没有关系
            String fileName = URLEncoder.encode("测试", "UTF-8").replaceAll("\\+", "%20");
            response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
            response.setHeader(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "*");
            //排除错误列
            HashSet<String> set = new HashSet<>();
            set.add("error");
            // 这里需要设置不关闭流
            EasyExcel.write(response.getOutputStream(), Telephone.class).excludeColumnFieldNames(set).autoCloseStream(Boolean.FALSE).sheet("模板")
                    .doWrite(telephoneMapper.selectList(queryWrapper));
        } catch (Exception e) {
            // 重置response
            response.reset();
            response.setContentType("application/json");
            response.setCharacterEncoding("utf-8");
            Map<String, String> map = MapUtils.newHashMap();
            map.put("status", "failure");
            map.put("message", "下载文件失败" + e.getMessage());
            response.getWriter().println(JSON.toJSONString(map));
        }
    }

    /**
     * 获取灾难类型列表
     *
     * @return
     */
    @GetMapping("/disasterType")
    @Log(operModule = "获取配置模块", operType = "获取灾难类型配置")
    public AjaxResult getDisasterType() {
        log.info("灾害类型配置");
        return telephoneService.getType();
    }

    /**
     * 获取灾害类型下拉列表
     *
     * @return
     */
    @GetMapping("/sgroupType")
    @Log(operModule = "配置模块", operType = "获取灾害类型配置")
    public AjaxResult getSgroupType() {
        log.info("获取灾害类型配置");
        return telephoneService.getTypeOfSgroup();
    }


    /**
     * 获取产品地区
     *
     * @return
     */
    @GetMapping("/productZone")
    @Log(operModule = "配置模块", operType = "获取产品地区配置")
    public AjaxResult getProductZone() {
        log.info("获取灾害类型配置");
        return telephoneService.getProductZone();
    }

    @PostMapping("/allDeleteList")
    public AjaxResult allDeleteList(@RequestBody List<Telephone> telephoneList) {
        log.info("批量删除");
        return telephoneService.allDeleteList(telephoneList);
    }

}

