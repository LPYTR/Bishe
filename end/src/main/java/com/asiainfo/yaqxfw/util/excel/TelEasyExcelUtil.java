package com.asiainfo.yaqxfw.util.excel;


import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.alibaba.excel.util.ListUtils;
import com.asiainfo.yaqxfw.entity.Telephone;
import com.asiainfo.yaqxfw.entity.WebUser;
import com.asiainfo.yaqxfw.mapper.TelephoneMapper;
import com.asiainfo.yaqxfw.util.StringUtils;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.Field;
import java.text.SimpleDateFormat;
import java.util.*;

@Slf4j
public class TelEasyExcelUtil extends AnalysisEventListener<Telephone> {

    private TelephoneMapper telephoneMapper;
    private String disaster = null;
    private String disastert = null;
    private String webUserCounty = null;
    private String webUserType = null;
    private Integer upSucceeded = 0;
    private Integer error = 0;
    private Integer addSueeded = 0;
    private Integer jurisdiction = 0;
    public HashMap<String, Integer> hashMap;
    public List<Telephone> cuow;

    public TelEasyExcelUtil(WebUser webUser, TelephoneMapper telephoneMapper) {
        hashMap = new HashMap<String, Integer>();
        cuow = new ArrayList<>();
        this.telephoneMapper = telephoneMapper;
        // 获取管理员级别
        webUserCounty = webUser.getCounty().trim();
        // 获取管理员类型
        webUserType = webUser.getType().trim();
        Integer jurisdiction = 0;
        if (StringUtils.isNotEmpty(webUserType)) {
            if (webUserType.contains("山洪")) {
                disaster = "山洪灾害";
                disastert = "山洪降水短临";
            } else if (webUserType.contains("地质")) {
                disaster = "地质灾害";
                disastert = "地灾降水短临";
            } else {
                disaster = webUserType;
                disastert = webUserType;
            }
        }
    }

    /**
     * 每隔5条存储数据库，实际使用中可以100条，然后清理list ，方便内存回收
     */
    private static final int BATCH_COUNT = 1000;
    /**
     * 缓存的数据
     */
    private List<Telephone> cachedDataList = ListUtils.newArrayListWithExpectedSize(BATCH_COUNT);

    /**
     * 这个每一条数据解析都会来调用
     *
     * @param telephone
     * @param context
     */
    @Override
    public void invoke(Telephone telephone, AnalysisContext context) {
        try {
            if (this.ping(telephone)) {
               /* if (telephone.getType().equals("地质灾害") && telephone.getRainforcastConfirm()) {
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

                // 判断是自己管理的数据才进行导入
                if (((telephone.getType().trim().equals(disastert)) || (telephone.getType().trim().equals(disaster))) &&
                        (webUserCounty.contains("雅安") ||  webUserCounty.contains("达州") ||
                                ((telephone.getCounty().trim()).contains(webUserCounty.substring(0, webUserCounty.length() - 1))))) {
                    // 判断导入数据与数据库中是否相同，相同则修改数据
                    QueryWrapper<Telephone> queryWrapper = new QueryWrapper<>();
                    queryWrapper.eq("tel", telephone.getTel());
                    queryWrapper.eq("type", telephone.getType());
                    if (telephoneMapper.exists(queryWrapper)) {
                        telephone.setLastServiceTime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
                        telephone.setEditTime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
                        // 存在则修改替换
                        telephoneMapper.update(telephone, queryWrapper);
                        upSucceeded++;
                    } else {
                        telephone.setLastServiceTime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
                        telephone.setEditTime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
                        telephone.setServiceCount(0);
                        //telephone.setFrequency(0);
                        // 插入数据
                        telephoneMapper.insert(telephone);
                        addSueeded++;
                    }
                } else {
                    telephone.setError("权限不足");
                    cuow.add(telephone);
                    jurisdiction++;
                }
            } else {
                error++;
            }
        } catch (Exception e) {
            telephone.setError(e.getMessage());
            cuow.add(telephone);
            error++;
            e.printStackTrace();
        }

    }

    /**
     * 所有数据解析完成了 都会来调用
     *
     * @param context
     */
    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        // 这里也要保存数据，确保最后遗留的数据也存储到数据库
        hashMap.put("upSucceeded", upSucceeded);
        hashMap.put("error", error);
        hashMap.put("addSueeded", addSueeded);
        hashMap.put("jurisdiction", jurisdiction);
        log.info("所有数据解析完成！");
    }

    /**
     * 加上存储数据库
     */
    private void saveData() {
        log.info("{}条数据，开始存储数据库！", cachedDataList.size());
        log.info("存储数据库成功！");
    }

    private boolean ping(Telephone telephone) {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(telephone.checkTel())
                .append(telephone.checkName())
                .append(telephone.checkProvince())
                .append(telephone.checkCity())
                .append(telephone.checkCounty())
                .append(telephone.checkTown())
                .append(telephone.checkFeatrueLabel())
                // .append(telephone.checkDuty()) //
                .append(telephone.checkOldPhone())
                .append(telephone.checkRainforcastConfirm())
                .append(telephone.checkSlevel())
                .append(telephone.checkType())
                .append(telephone.checkSgroup());
        if (StringUtils.isNotEmpty(stringBuilder)) {
            telephone.setError(stringBuilder.toString());
            cuow.add(telephone);
            return false;
        }
        return true;
    }


    @Override
    public void invokeHeadMap(Map<Integer, String> headMap, AnalysisContext context) {
        // 获取数据实体的字段列表
        Field[] fields = Telephone.class.getDeclaredFields();
        // 遍历字段进行判断
        for (Field field : fields) {
            // 获取当前字段上的ExcelProperty注解信息
            ExcelProperty fieldAnnotation = field.getAnnotation(ExcelProperty.class);
            // 判断当前字段上是否存在ExcelProperty注解
            if (fieldAnnotation != null && !fieldAnnotation.value()[0].equals("错误原因")) {
                // 存在ExcelProperty注解则根据注解的index索引到表头中获取对应的表头名
                String headName = headMap.get(fieldAnnotation.index());
                // 判断表头是否为空或是否和当前字段设置的表头名不相同
                if (StringUtils.isEmpty(headName) || !headName.equals(fieldAnnotation.value()[0])) {
                    // 如果为空或不相同，则抛出异常不再往下执行
                    error++;
                    this.doAfterAllAnalysed(context);
                    Telephone telephone = new Telephone();
                    telephone.setError("模板错误，请检查导入模板");
                    cuow.add(telephone);
                    throw new RuntimeException("模板错误，请检查导入模板");
                }
            }
        }
    }
}
