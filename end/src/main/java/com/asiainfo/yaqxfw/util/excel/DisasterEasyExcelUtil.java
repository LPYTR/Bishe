package com.asiainfo.yaqxfw.util.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.alibaba.excel.read.listener.ReadListener;
import com.asiainfo.yaqxfw.entity.DisasterPointInfo;
import com.asiainfo.yaqxfw.entity.WebUser;
import com.asiainfo.yaqxfw.mapper.DisasterPointInfoMapper;
import com.asiainfo.yaqxfw.service.IDisasterPointInfoService;
import com.asiainfo.yaqxfw.util.AjaxResult;
import com.asiainfo.yaqxfw.util.StringUtils;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Field;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Pattern;

@Slf4j
public class DisasterEasyExcelUtil extends AnalysisEventListener<DisasterPointInfo> {
    private String webUserCounty=null;
    private String webUserType=null;
    private Integer upSucceeded=0;
    private Integer error=0;
    private Integer addSueeded=0;
    private Integer jurisdiction=0;
    public HashMap<String,Integer> hashMap;

    public static final String isLonLet="^\\s*(-|\\+)?\\d+\\.(\\d{7})\\s*$";
    private IDisasterPointInfoService disasterPointInfoService;
    private DisasterPointInfoMapper disasterPointInfoMapper;
    public List<DisasterPointInfo> cuowu;

    public DisasterEasyExcelUtil(WebUser webUser, IDisasterPointInfoService disasterPointInfoService,DisasterPointInfoMapper disasterPointInfoMapper) {
        this.disasterPointInfoService=disasterPointInfoService;
        this.disasterPointInfoMapper=disasterPointInfoMapper;
        hashMap=new HashMap<String,Integer>();
        cuowu=new ArrayList<>();
        // 获取管理县区
         webUserCounty = webUser.getCounty().trim();
        // 获取管理类型
         webUserType = webUser.getType().trim();
    }

    @Override
    public void invoke(DisasterPointInfo disasterPointInfo, AnalysisContext analysisContext) {
        try {
            if (this.ping(disasterPointInfo)) {
                // 判断是自己管理的数据才进行导入
                if (((webUserCounty.contains("雅安")) || (disasterPointInfo.getCounty().trim().contains(webUserCounty.substring(0, webUserCounty.length() - 1)))) &&
                        (disasterPointInfo.getType().trim().equals(webUserType))) {
//                    if (Pattern.matches(isLonLet, disasterPointInfo.getLon().toString()) && Pattern.matches(isLonLet, disasterPointInfo.getLat().toString())) {
                        QueryWrapper<DisasterPointInfo> queryWrapper = new QueryWrapper<>();
                        queryWrapper.eq("dsid", disasterPointInfo.getDsid().trim());
                        if (disasterPointInfoMapper.exists(queryWrapper)) {
                            disasterPointInfo.setEditTime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
                            // 存在则修改替换
                            disasterPointInfoService.importDisasterPointInfo(disasterPointInfo, queryWrapper, 1);
                            upSucceeded++;
                        } else {
                            disasterPointInfo.setEditTime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
                            // 插入数据
                            disasterPointInfoService.importDisasterPointInfo(disasterPointInfo, null, 2);
                            addSueeded++;
                        }
//                    } else {
//                        disasterPointInfo.setError("经纬度异常");
//                        cuowu.add(disasterPointInfo);
//                        error++;
//                    }
                } else {
                    disasterPointInfo.setError("权限不足");
                    cuowu.add(disasterPointInfo);
                    jurisdiction++;
                }
            }else {
                error++;
            }
        }catch (Exception e){
            disasterPointInfo.setError(e.getMessage());
            cuowu.add(disasterPointInfo);
            error++;
            e.printStackTrace();
        }
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext analysisContext) {
        hashMap.put("upSucceeded",upSucceeded);
        hashMap.put("error",error);
        hashMap.put("addSueeded",addSueeded);
        hashMap.put("jurisdiction",jurisdiction);
        log.info("所有数据解析完成！");
    }

    private boolean ping(DisasterPointInfo disasterPointInfo){
        // 参数校验
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder//.append(disasterPointInfo.checkClazz())
                .append(disasterPointInfo.checkDsname())
                //.append(disasterPointInfo.checkLon())
                //.append(disasterPointInfo.checkLat())
                .append(disasterPointInfo.checkProvince())
                .append(disasterPointInfo.checkCity())
                .append(disasterPointInfo.checkCounty())
                .append(disasterPointInfo.checkTown())
                .append(disasterPointInfo.checkType());
        // 参数不合法
        if(StringUtils.isNotEmpty(stringBuilder.toString())){
            disasterPointInfo.setError(stringBuilder.toString());
            cuowu.add(disasterPointInfo);
            return false;
        }
        return true;
    }

    @Override
    public void invokeHeadMap(Map<Integer, String> headMap, AnalysisContext context) {
        Field[] fields = DisasterPointInfo.class.getDeclaredFields();
        for (Field field : fields) {
            ExcelProperty annotation = field.getAnnotation(ExcelProperty.class);
            if (annotation!=null&&!annotation.value()[0].equals("错误原因")){
                String headName= headMap.get(annotation.index());
                // 判断表头是否为空或是否和当前字段设置的表头名不相同
                if (StringUtils.isEmpty(headName) || !headName.equals(annotation.value()[0])) {
                    error++;
                    this.doAfterAllAnalysed(context);
                    DisasterPointInfo pointInfo = new DisasterPointInfo();
                    pointInfo.setError("模板错误，请检查导入模板");
                    cuowu.add(pointInfo);
                    throw new RuntimeException("模板错误，请检查导入模板");
                }
            }
        }
    }
}
