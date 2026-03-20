package com.asiainfo.yaqxfw.controller;


import cn.hutool.json.JSONObject;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.util.MapUtils;
import com.alibaba.fastjson.JSON;
import com.asiainfo.yaqxfw.annotation.Log;
import com.asiainfo.yaqxfw.entity.DisasterPointInfo;
import com.asiainfo.yaqxfw.entity.Telephone;
import com.asiainfo.yaqxfw.entity.WebUser;
import com.asiainfo.yaqxfw.mapper.DisasterPointInfoMapper;
import com.asiainfo.yaqxfw.service.IDisasterPointInfoService;
import com.asiainfo.yaqxfw.util.AjaxResult;
import com.asiainfo.yaqxfw.util.StringUtils;
import com.asiainfo.yaqxfw.util.TokenProvider;
import com.asiainfo.yaqxfw.util.excel.DisasterEasyExcelUtil;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 前端控制器
 * </p>
 *
 * @author LinPeng
 * @since 2022-08-12
 */
@RestController
@RequestMapping("/disasterPoint")
@Slf4j
public class DisasterPointInfoController {

    @Autowired
    private IDisasterPointInfoService iDisasterPointInfoService;

    @Autowired
    private DisasterPointInfoMapper disasterPointInfoMapper;
    @Autowired
    private TokenProvider tokenProvider;

    // 新运营端代码

    /**
     * 查询灾害点和隐患点
     *
     * @param pageNum
     * @param pageSize
     * @param city
     * @param county
     * @param town
     * @param type
     * @return
     */
    @GetMapping("/list")
    public AjaxResult list(@RequestParam("pageNum") Integer pageNum,
                           @RequestParam("pageSize") Integer pageSize,
                           @RequestParam(required = false, value = "city") String city,
                           @RequestParam(required = false, value = "county") String county,
                           @RequestParam(required = false, value = "town") String town,
                           @RequestParam(required = false, value = "dsname") String dsname,
                           @RequestParam(required = false, value = "type") String type) {
        return iDisasterPointInfoService.list(pageNum, pageSize, city, county, town, dsname, type);
    }

    /**
     * 新增灾害点或者隐患点
     *
     * @param disasterPointInfo
     * @return
     */
    @PostMapping("/add")
    @ResponseBody
    @Log(operModule = "灾害点或隐患点模块", operType = "增加数据")
    public AjaxResult add(DisasterPointInfo disasterPointInfo) {
        log.info("新增灾害点或隐患点");
        return iDisasterPointInfoService.add(disasterPointInfo);
    }

    /**
     * 修改数据
     *
     * @param disasterPointInfo
     * @return
     */
    @PostMapping("/update")
    @ResponseBody
    @Log(operModule = "灾害点或隐患点模块", operType = "修改数据")
    public AjaxResult modify(DisasterPointInfo disasterPointInfo) {
        log.info("更新灾害点或隐患点数据");
        return iDisasterPointInfoService.modify(disasterPointInfo);
    }


    /**
     * 删除数据
     *
     * @param id
     * @return
     */
    @GetMapping("/del")
    @Log(operModule = "灾害点或隐患点模块", operType = "删除数据")
    public AjaxResult del(@RequestParam("id") Integer id) {
        log.info("删除删除灾害点或隐患点");
        return iDisasterPointInfoService.del(id);
    }

    /**
     * 从excel表中导入数据
     *
     * @param multipartFile
     * @return
     * @throws IOException
     */
    @PostMapping("/importDisasterPoint")
    @Log(operModule = "灾害点或隐患点模块", operType = "导入数据")
    public void importDisasterPoint(@NotNull MultipartFile multipartFile, HttpServletResponse response) {
        log.info("导入灾害点和隐患点");
        // 获取当前登录用户
        WebUser webUser = tokenProvider.getWebUser();
        // 获取管理县区
        String webUserCounty = webUser.getCounty().trim();
        // 获取管理类型
        String webUserType = webUser.getType().trim();
        FileOutputStream fileOutputStream = null;
        DisasterEasyExcelUtil easyExcelUtil = null;
        try {
            easyExcelUtil = new DisasterEasyExcelUtil(webUser, iDisasterPointInfoService, disasterPointInfoMapper);
            EasyExcel.read(multipartFile.getInputStream(), DisasterPointInfo.class, easyExcelUtil).sheet().doRead();
        } catch (IOException e) {
            throw new RuntimeException(e);
        } finally {
            try {
                PrintWriter writer = response.getWriter();
                JSONObject jsonObject = new JSONObject();
                HashMap<String, Integer> map = new HashMap<>();
                jsonObject.putAll(easyExcelUtil.hashMap);
                response.setCharacterEncoding("utf-8");
                response.setContentType("application/json");
                response.setHeader("Content-Type", "text/html");
                writer.write(jsonObject.toString());
                writer.close();
                if (easyExcelUtil.cuowu.size() > 0) {
                    File file = new File(System.getProperty("user.dir") + System.getProperty("file.separator") + "异常信息.xlsx");
                    fileOutputStream = new FileOutputStream(file);
                    EasyExcel.write(fileOutputStream, DisasterPointInfo.class).autoCloseStream(Boolean.FALSE).sheet("模板")
                            .doWrite(easyExcelUtil.cuowu);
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

    @PostMapping("/importResults")
    public void importResults(HttpServletResponse response) {
        File file = new File(System.getProperty("user.dir") + System.getProperty("file.separator") + "异常信息.xlsx");
        FileInputStream inputStream = null;
        ServletOutputStream outputStream = null;
        try {
            if (file.exists()) {
                byte[] bytes = new byte[1024];
                inputStream = new FileInputStream(file);
                outputStream = response.getOutputStream();
                int len = 0;
                while ((len = inputStream.read(bytes)) != -1) {
                    outputStream.write(bytes, 0, len);
                }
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

    /**
     * 文件下载并且失败的时候返回json（默认失败了会返回一个有部分数据的Excel）
     *
     * @since 2.1.1
     */
    @GetMapping("/download")
    public void downloadFailedUsingJson(HttpServletResponse response,
                                        @RequestParam("county") String county,
                                        @RequestParam("town") String town,
                                        @RequestParam("dsname") String dsname,
                                        @RequestParam("type") String type) throws IOException {
        // 构造查询条件
        HashMap<String, String> hashMap = new HashMap<>();
        // 县查询条件
        if (StringUtils.isNotEmpty(county)) {
            // 县筛选条件
            if (county.length() >= 3) {
                hashMap.put("county", "%" + county.substring(0, county.length() - 1).trim() + "%");
            } else {
                hashMap.put("county", "%" + county.trim() + "%");
            }
        }
        // 乡镇查询条件
        if (StringUtils.isNotEmpty(town)) {
            hashMap.put("town", "%" + town.trim() + "%");
        }
        // 地区模糊查询
        if (StringUtils.isNotEmpty(dsname)) {
            hashMap.put("dsname", "%" + dsname.trim() + "%");
        }
        // 查找灾害类型
        if (StringUtils.isNotEmpty(type)) {
            hashMap.put("type", "%" + type.trim() + "%");
        }
        // 这里注意 有同学反应使用swagger 会导致各种问题，请直接用浏览器或者用postman
        try {
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            // 这里URLEncoder.encode可以防止中文乱码 当然和easyexcel没有关系
            String fileName = URLEncoder.encode("测试", "UTF-8").replaceAll("\\+", "%20");
            response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
            //response.setHeader(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN,"*");
            List<DisasterPointInfo> dowDisasterPointInfo = disasterPointInfoMapper.getDowDisasterPointInfo(hashMap);
            for (DisasterPointInfo pointInfo : dowDisasterPointInfo) {
                for (Telephone telephone : pointInfo.getTelephones()) {
                    if (pointInfo.getPersonLiable() != null && pointInfo.getPersonLiable() != "") {
                        pointInfo.setPersonLiable(pointInfo.getPersonLiable() + "," + telephone.getTel());
                    } else {
                        pointInfo.setPersonLiable(telephone.getTel());
                    }
                }
                pointInfo.setTelephones(null);
            }
            System.out.println("------------------------------------------------");
            System.out.println("dowDisasterPointInfo == " + dowDisasterPointInfo);
            System.out.println("++++++++++++++++++++++++++++++++++++++++++++++++");
            //排除列
            HashSet<String> set = new HashSet<>();
            set.add("error");
            // 这里需要设置不关闭流
            EasyExcel.write(response.getOutputStream(), DisasterPointInfo.class).excludeColumnFieldNames(set).autoCloseStream(Boolean.FALSE).sheet("模板")
                    .doWrite(dowDisasterPointInfo);
        } catch (Exception e) {
            e.printStackTrace();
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
     * 查询责任人
     *
     * @return
     */
    @GetMapping("/selectResponsiblePerson")
    @Log(operModule = "灾害点或隐患点模块", operType = "查询责任人")
    public AjaxResult findResponsiblePerson(DisasterPointInfo disasterPointInfo) {
        log.info("查询责任人");
        return iDisasterPointInfoService.selectResponsiblePerson(disasterPointInfo);
    }

    /**
     * 责任人的增删改
     *
     * @param tel
     * @param dsid
     * @param operationType
     * @return
     */
    @GetMapping("/ResponsiblePersonOperation")
    @Log(operModule = "灾害点或隐患点模块", operType = "查询操作")
    public AjaxResult operationResponsiblePerson(@RequestParam("tel") String tel,
                                                 @RequestParam("dsid") String dsid,
                                                 @RequestParam("operationType") Integer operationType) {
        log.info("责任人操作");
        return iDisasterPointInfoService.modifyResponsiblePerson(tel, dsid, operationType);
    }


    // 小程序端代码

    /**
     * 提供地质灾害隐患点降水实况和预报数据列表展示
     *
     * @param county
     * @param town
     * @param type
     * @return
     */
    @GetMapping("/listOfRainOfGeology")
    public AjaxResult selectRainOfGeology(String county, String town, String type) {
        log.info("提供地质灾害隐患点降水实况和预报数据列表展示");
        return iDisasterPointInfoService.listOfMobile(county, town, type);
    }

    /**
     * 根据对应的sid找到防灾责任人
     *
     * @param sid
     * @return
     */
    @GetMapping("/disasterPointInfoPersons")
    public AjaxResult disasterPointInfoPersons(@RequestParam("sid") String sid) {
        log.info("防灾责任人查询");
        return iDisasterPointInfoService.disasterPointInfoPersons(sid);
    }

    /**
     * 灾害预警查询
     *
     * @param county
     * @param town
     * @param type
     * @param smsSendTime
     * @param confirmTime
     * @return
     */
    @GetMapping("/disasterEarlyWarning")
    public AjaxResult selectDisasterEarlyWarningCon(
            @RequestParam(value = "county", required = true) String county,
            @RequestParam(value = "town", required = true) String town,
            @RequestParam(value = "type", required = true) String type,
            @RequestParam(value = "smsSendTime", required = false) String smsSendTime,
            @RequestParam(value = "confirmTime", required = false) String confirmTime) {
        log.info("灾害预警查询");
        return iDisasterPointInfoService.listDisasterEarlyWarning(county, town, type, smsSendTime, confirmTime);
    }

    /**
     * 找出所有的类型
     *
     * @return
     */
    @GetMapping("/listTypes")
    public AjaxResult selectTypes() {
        log.info("全部类型查询");
        return iDisasterPointInfoService.listTypes();
    }

    @GetMapping("/selectResponsible")
    public AjaxResult selectResponsible(DisasterPointInfo disasterPointInfo) {
        return iDisasterPointInfoService.selectResponsible(disasterPointInfo);
    }

    @PostMapping("/allDeleteList")
    public AjaxResult allDeleteList(@RequestBody List<DisasterPointInfo> disasterPointInfos) {
        return iDisasterPointInfoService.allDeleteList(disasterPointInfos);
    }
}

