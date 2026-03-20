package com.asiainfo.yaqxfw.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.asiainfo.yaqxfw.entity.*;
import com.asiainfo.yaqxfw.mapper.ProductInfoMapper;
import com.asiainfo.yaqxfw.mapper.WeInterfaceLogMapper;
import com.asiainfo.yaqxfw.mapper.WeSpeechCraftMapper;
import com.asiainfo.yaqxfw.mapper.WeTaskConfigMapper;
import com.asiainfo.yaqxfw.service.ICalloutService;
import com.asiainfo.yaqxfw.service.ManualTaskDetailService;
import com.asiainfo.yaqxfw.util.RedisUtil;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 外呼服务类 接口 实现
 */
@Service
public class CalloutServiceImpl implements ICalloutService {

    private transient static final Logger log = LoggerFactory.getLogger(CalloutServiceImpl.class);

    // 用户姓名
    private final static String USERNAME = "13547421907@139.com";

    // 秘钥
    private final static String API_KEY = "724a8e7d-15d3-46e5-8b22-0d7952a7d5ab";

    // 租户id
    private final static String ENT_ID = "c9414be7f76c415c9cba7beeec9d2206";

    // 外显号码 山洪灾害
    private final static String OUT_CALLERS_01 = "08353603777";

    // 外显号码 地质灾害、降水短临
    private final static String OUT_CALLERS_02 = "08353603778";

    // 操作用户ID
    private final static String CREATE_BY = "b02aca43e19d4b6886c2e85dc9059453";

    // 操作用户名
    private final static String CREATE_USER = "四川雅安气象局";

    // 任务名称
    private final static String TASK_NAME = "YAQXJ_CALLOUT";

    // 是否生产配置
    private static final boolean IS_PRODUCT = true;

    //tochange 正式地址
    private final static String CONTEXT_PATH = IS_PRODUCT ? "https://api.deskpro.cn" : "https://api.deskpro.cn";

    // token接口调用 请求方式 POST
    private final static String SCCESTOKEN = CONTEXT_PATH + "/scces/inner/sctm/openApi/sccestoken";

    // 新增创建话术对外接口 请求方式 POST
    // 话术名称规则 雅安气象局 + 年月日时分秒
    private final static String QUICK_CREATE_FC = CONTEXT_PATH + "/scces/inner/arpd/openApi/quickCreateFC";

    // 新建外呼任务 请求方式 POST
    private final static String SAVE_TASK = CONTEXT_PATH + "/scces/inner/artm/openApi/saveTask";

    // 查询外呼任务的话单 请求方式 POST
    private final static String QUERY_CALL_INFO = CONTEXT_PATH + "/scces/inner/artm/openApi/queryCallInfo";

    // 缓存外呼TOKEN的redis Key
    private final static String CALLOUT_TOKEN = "callout_token";

    // 时间格式化 0000-00-00
    private final static String YYYY_MM_DD_FMT = "yyyy-MM-dd";

    // 时间格式化 yyyyMMddHHmmss
    private final static String YYYYMMDDHHMMSS_FMT = "yyyyMMddHHmmss";

    // 时间格式化 yyyyMM
    private final static String YYYYMM_FMT = "yyyyMM";

    @Autowired
    @Qualifier("restTemplate2")
    RestTemplate restTemplate;

    @Autowired
    @Qualifier("redisUtil")
    RedisUtil redisUtil;

    @Autowired(required = false)
    ProductInfoMapper productInfoMapper;

    @Autowired(required = false)
    WeSpeechCraftMapper weSpeechCraftMapper;

    @Autowired(required = false)
    WeTaskConfigMapper weTaskConfigMapper;

    @Autowired(required = false)
    WeInterfaceLogMapper weInterfaceLogMapper;


    @Autowired(required = false)
    ManualTaskDetailService manualTaskDetailService;

    /**
     * token接口
     *
     * @param username 用户姓名 支持坐席手机号、邮箱、工号
     * @param apiKey   密钥
     * @return
     * @throws Exception
     */
    @Override
    public Map<String, Object> sccestoken(String username, String apiKey) throws Exception {
        Map<String, Object> map = new HashMap<String, Object>();

        String rtnCode = "-1";
        String rtnMsg = "";

        try {
            HttpHeaders headers = new HttpHeaders();
            MediaType contentType = MediaType.parseMediaType("application/json;charset=UTF-8");
            headers.setContentType(contentType);
            headers.add(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON.toString());

            /**
             * 请求报文示例：
             * {
             *   "username": "17789891234"，
             *   "apiKey"  : "as2d3-sad3-svtboopp0-12345"
             * }
             */

            // 请求对象
            JSONObject requestJson = new JSONObject();

            // 用户姓名 必填
            requestJson.put("username", username);

            // 密钥 必填
            requestJson.put("apiKey", apiKey);

            log.info(requestJson.toJSONString());

            HttpEntity<String> requestEntity = new HttpEntity<>(requestJson.toJSONString(), headers);
            ResponseEntity<JSONObject> responseEntity = restTemplate.postForEntity(SCCESTOKEN, requestEntity, JSONObject.class);

            /**
             * 返回报文示例：
             * {
             *   "returnCode": "0",
             *   "returnMessage": "",
             *   "bean": {
             *     "msgMessage": "成功",
             *     "msgCode": 0,
             *     "token": "eyJoexAioiJKV10iLCJhbGcioi]IUzI1NiJ9. eyJkb21haw50YW1l1joienp5MDkxNHgwMDIi LCJpc3MioiJibw9zIiwibGgnawspb2RITioiMTMXOTU3NiMxMDIiLCJleHAioiE2MTIOMzU3OD USTnV77X1JZCI61i01NGJiMiMyOGIOZi02ZWFhYzA2Yzg1ZiU1YiFmOGNiInoHR1uf6vtghGDaPSD8L8C1d bt1T402vxf7p17v92CFI"
             *   },
             *   "beans": [],
             *   "object": {}
             * }
             */
            JSONObject responseObj = null;
            if (responseEntity.getStatusCode() == HttpStatus.OK) {
                JSONObject responseBody = responseEntity.getBody();
                responseObj = responseBody;
                log.info("CalloutService.sccestoken：" + responseBody.toJSONString());
                String returnCode = responseBody.getString("returnCode");
                String returnMessage = responseBody.getString("returnMessage");
                map.put("returnCode", returnCode);
                map.put("returnMessage", returnMessage);
                map.put("rtnCode", returnCode);
                map.put("rtnMsg", returnMessage);
                if ("0".equals(returnCode)) {
                    JSONObject bean = responseBody.getJSONObject("bean");
                    if (bean != null) {
                        String msgCode = bean.getString("msgCode");
                        String msgMessage = bean.getString("msgMessage");
                        String token = bean.getString("token");
                        map.put("msgCode", msgCode);
                        map.put("msgMessage", msgMessage);
                        map.put("token", token);
                    }
                } else {
                    rtnCode = "1";
                    rtnMsg = "failure";
                    map.put("rtnCode", rtnCode);
                    map.put("rtnMsg", rtnMsg);
                }
            } else {
                JSONObject responseBody = responseEntity.getBody();
                responseObj = responseBody;
                log.info("CalloutService.sccestoken：" + responseBody.toJSONString());
                rtnCode = "1";
                rtnMsg = "failure";
                map.put("rtnCode", rtnCode);
                map.put("rtnMsg", rtnMsg);
            }
            try {
                // 记录接口调用结果
                WeInterfaceLog weInterfaceLog = new WeInterfaceLog();
                weInterfaceLog.setRequestUrl(SCCESTOKEN);
                weInterfaceLog.setMethod("sccestoken");
                weInterfaceLog.setRequestDetail(requestJson.toJSONString());
                if (responseObj == null) {
                    responseObj = new JSONObject();
                    responseObj.put("rtnCode", "-1");
                    responseObj.put("rtnMsg", "未获取到返回值");
                }
                weInterfaceLog.setResponseDetail(responseObj.toJSONString());
                insertWeInterfaceLog(weInterfaceLog);
            } catch (Exception e) {
                // e.printStackTrace();
                log.error("CalloutService.sccestoken -> insertWeInterfaceLog", e);
            }
        } catch (RestClientException e) {
            // e.printStackTrace();
            log.error("CalloutService.sccestoken", e);
            rtnCode = "-1";
            rtnMsg = "error";
            map.put("rtnCode", rtnCode);
            map.put("rtnMsg", rtnMsg);
        } catch (Exception e) {
            log.error("CalloutService.sccestoken", e);
            rtnCode = "-1";
            rtnMsg = "error";
            map.put("rtnCode", rtnCode);
            map.put("rtnMsg", rtnMsg);
        }

        return map;
    }

    /**
     * 创建话术
     *
     * @param token
     * @param fcName
     * @param context
     * @return
     * @throws Exception
     */
    @Override
    public Map<String, Object> quickCreateFC(String token, String fcName, String context) throws Exception {
        Map<String, Object> map = new HashMap<String, Object>();

        String rtnCode = "-1";
        String rtnMsg = "";

        try {
            HttpHeaders headers = new HttpHeaders();
            MediaType contentType = MediaType.parseMediaType("application/json;charset=UTF-8");
            headers.setContentType(contentType);
            headers.add(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON.toString());
            headers.add(HttpHeaders.AUTHORIZATION, token);

            // 请求对象
            JSONObject requestJson = new JSONObject();

            // 租户id 必填
            String entId = ENT_ID;
            requestJson.put("entId", entId);
            requestJson.put("fcName", fcName);
            requestJson.put("context", context);

            log.info(requestJson.toJSONString());

            HttpEntity<String> requestEntity = new HttpEntity<>(requestJson.toJSONString(), headers);
            ResponseEntity<JSONObject> responseEntity = restTemplate.postForEntity(QUICK_CREATE_FC, requestEntity, JSONObject.class);

            JSONObject responseObj = null;

            if (responseEntity.getStatusCode() == HttpStatus.OK) {
                JSONObject responseBody = responseEntity.getBody();
                responseObj = responseBody;
                log.info("CalloutService.quickCreateFCOpt：" + responseBody.toJSONString());
                String returnCode = responseBody.getString("returnCode");
                String returnMessage = responseBody.getString("returnMessage");
                map.put("returnCode", returnCode);
                map.put("returnMessage", returnMessage);
                map.put("rtnCode", returnCode);
                map.put("rtnMsg", returnMessage);
                if ("0".equals(returnCode)) {
                    JSONObject bean = responseBody.getJSONObject("bean");
                    if (bean != null) {
                        String re_fcId = bean.getString("fcId");
                        String re_fcState = bean.getString("fcState");
                        map.put("fcId", re_fcId);
                        map.put("fcState", re_fcState);
                    }
                } else {
                    rtnCode = "1";
                    rtnMsg = "failure";
                    map.put("rtnCode", rtnCode);
                    map.put("rtnMsg", rtnMsg);
                }
            } else {
                JSONObject responseBody = responseEntity.getBody();
                responseObj = responseBody;
                log.info("CalloutService.quickCreateFC：" + responseBody.toJSONString());
                rtnCode = "1";
                rtnMsg = "failure";
                map.put("rtnCode", rtnCode);
                map.put("rtnMsg", rtnMsg);
            }
            try {
                // 记录接口调用结果
                WeInterfaceLog weInterfaceLog = new WeInterfaceLog();
                weInterfaceLog.setRequestUrl(QUICK_CREATE_FC);
                weInterfaceLog.setMethod("quickCreateFC");
                weInterfaceLog.setRequestDetail(requestJson.toJSONString());
                if (responseObj == null) {
                    responseObj = new JSONObject();
                    responseObj.put("rtnCode", "-1");
                    responseObj.put("rtnMsg", "未获取到返回值");
                }
                weInterfaceLog.setResponseDetail(responseObj.toJSONString());
                insertWeInterfaceLog(weInterfaceLog);
            } catch (Exception e) {
                // e.printStackTrace();
                log.error("CalloutService.quickCreateFC -> insertWeInterfaceLog", e);
            }
        } catch (RestClientException e) {
            // e.printStackTrace();
            log.error("CalloutService.quickCreateFC", e);
            rtnCode = "-1";
            rtnMsg = "error";
            map.put("rtnCode", rtnCode);
            map.put("rtnMsg", rtnMsg);
        } catch (Exception e) {
            log.error("CalloutService.quickCreateFC", e);
            rtnCode = "-1";
            rtnMsg = "error";
            map.put("rtnCode", rtnCode);
            map.put("rtnMsg", rtnMsg);
        }

        return map;
    }

    /**
     * 创建外呼任务
     *
     * @param token
     * @param fcId
     * @param recallCount
     * @param recallInterval
     * @param outCallers
     * @param userList
     * @return
     * @throws Exception
     */
    @Override
    public Map<String, Object> saveTask(
            String token, String fcId, Integer recallCount, Integer recallInterval, String outCallers,
            List<CalloutUser> userList) throws Exception {
        Map<String, Object> map = new HashMap<String, Object>();

        String rtnCode = "-1";
        String rtnMsg = "";

        try {
            HttpHeaders headers = new HttpHeaders();
            MediaType contentType = MediaType.parseMediaType("application/json;charset=UTF-8");
            headers.setContentType(contentType);
            headers.add(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON.toString());
            headers.add(HttpHeaders.AUTHORIZATION, token);

            /**
             * 请求报文示例：
             * {
             *   "entId": "8db4d243a4c041e1a1cb00c44d0e5033", // 2.租户id
             *   "fcId": "f083e90d58e74d4e98f7d8041b6632f1", // 4.话术id
             *   "taskName": "测试04", // 5.任务名称
             *   "remark": "", // 6.备注
             *   "robotNum": 1, // 7.机器人数量
             *   "outCallers": "037962990541", // 8.外显号
             *   "isAllday": 1, // 9.周末外呼吗?
             *   "planStime": "2020-08-03", // 10.任务开始日期
             *   "planEtime": "2020-09-23", // 11.任务截止日期
             *   "forever": 1, // 12.是否永久执行
             *   "recallCount": 0, // 13.重呼次数
             *   "campon": 1, // 14.预占数
             *   "createBy": "", // 15.操作用户ID
             *   "createUser": "测试用户", // 16.操作用户名
             *   "callTime": [ // 发起外呼任务的时间段
             *     {
             *       "beginTime": "07:00:00", // 开始时间
             *       "endTime": "23:59:00" // 结束时间
             *     }
             *   ],
             *   "calledInfo": [ // 客户信息（被叫）
             *     {
             *       "phone": "15138981090", // 电话
             *       "name": "zhangsan", // 姓名
             *       "remark": "demo" // 备注
             *       "variable": [
             *         { "key": "姓名+称谓", "value": "李先生" },
             *         { "key": "保险产品", "value": "重疾险" }
             *       ]
             *     }
             *   ]
             * }
             */

            // 请求对象
            JSONObject requestJson = new JSONObject();

            // 租户id 必填
            String entId = ENT_ID;
            requestJson.put("entId", entId);

            // 话术id 必填
            requestJson.put("fcId", fcId);

            // 任务名称 必填
            String taskName = getTaskName();
            requestJson.put("taskName", taskName);

            // 备注 非必填
            String remark = "";
            requestJson.put("remark", remark);

            // 机器人数量 必填 最高100个
            Integer robotNum = Integer.valueOf("100");
            requestJson.put("robotNum", robotNum);

            // 外显号 非必填
            requestJson.put("outCallers", outCallers);

            // 是否周末外呼 0周未不外呼，1周未外呼 必填
            Integer isAllday = Integer.valueOf("1");
            requestJson.put("isAllday", isAllday);

            // 任务开始日期、结束日期初始化 暂时写为 当天开始，当天结束
            SimpleDateFormat sdfYYYYMMDD = new SimpleDateFormat(YYYY_MM_DD_FMT);
            Timestamp today = new Timestamp(System.currentTimeMillis());
            String today_yyyymmdd = sdfYYYYMMDD.format(today);

            // 任务开始日期 必填
            String planStime = today_yyyymmdd;

            // 任务结束日期 必填
            String planEtime = today_yyyymmdd;

            requestJson.put("planStime", planStime);
            requestJson.put("planEtime", planEtime);

            // 是否永久 0：不是永久 1：永久 默认：0 必填
            // 任务开始日期，任务结束日期互斥，如果选择永久执行，就无法选择开始日期和结束日期，反之亦然。
            // 默认写0 开始和结束时间 按需求填写
            // 此处设置为永久执行
            Integer forever = Integer.valueOf("1");
            requestJson.put("forever", forever);

            // 重呼次数 非必填
            requestJson.put("recallCount", recallCount);

            // 重呼间隔 非必填 单位分钟。取值范围为2-480，超出这个范围，默认40。
            // 暂时设置间隔为5分钟
            requestJson.put("recallInterval", recallInterval);

            // 预占数 非必填 是本次外呼任务要占用的机器人数量 暂时不使用
            // 建议和机器人数一致 （campon 这个值也得填  和 robotNum  一致 重呼要点)
            Integer campon = Integer.valueOf("100");
            requestJson.put("campon", campon);

            // 操作用户 必填
            String createBy = CREATE_BY;
            requestJson.put("createBy", createBy);

            // 操作用户名 必填
            String createUser = CREATE_USER;
            requestJson.put("createUser", createUser);

            // 发起外呼任务的时间段 必填
            JSONArray callTime = new JSONArray();

            // 增加一个时段 00:00:00 - 23:59:59
            JSONObject callTime01 = new JSONObject();
            callTime01.put("beginTime", "00:00:00");
            callTime01.put("endTime", "23:59:59");
            callTime.add(callTime01);

            requestJson.put("callTime", callTime);

            // 客户信息（被叫）
            JSONArray calledInfo = new JSONArray();

            // 增加外呼用户
            for (CalloutUser calloutUser : userList) {
                String userPhone = calloutUser.getTel();
                String userName = calloutUser.getName();
                String userRemark = calloutUser.getRemark();
                JSONObject calledInfoObj = new JSONObject();
                calledInfoObj.put("phone", userPhone);
                calledInfoObj.put("name", userName);
                calledInfoObj.put("remark", userRemark);
                calledInfo.add(calledInfoObj);
            }
            requestJson.put("calledInfo", calledInfo);

            log.info(requestJson.toJSONString());

            // FIXME 测试模拟数据，直接返回模拟数据
            HttpEntity<String> requestEntity = new HttpEntity<>(requestJson.toJSONString(), headers);
            ResponseEntity<JSONObject> responseEntity = restTemplate.postForEntity(SAVE_TASK, requestEntity, JSONObject.class);

            /**
             * 返回报文示例：
             * {
             *   "returnCode": "0",
             *   "returnMessage": "",
             *   "bean": {
             *     "entId": "c9414be7f76c415c9cba7beeec9d2206",
             *     "taskId": "5e540272b1294d4093db0fe980f66768",
             *     "taskDeResults": [
             *       {
             *         "phone": "13056560964",
             *         "taskdeId": "2e42914577ef437cbff03806a778de99",
             *         "name": "zhangsan",
             *         "state": "0"
             *       }
             *     ]
             *   },
             *   "object": {},
             *   "beans": [],
             * }
             */

            JSONObject responseObj = null;

            // 测试数据
//            responseObj = new JSONObject();
//            responseObj.put("rtnCode", "0");
//            responseObj.put("rtnMsg", "ok");
//            map.put("rtnCode", "0");
//            map.put("rtnMsg", "ok");

            // 返回值，用于持久化
            map.put("taskName", taskName);

            // 处理请求返回，开始
            if (responseEntity.getStatusCode() == HttpStatus.OK) {
                JSONObject responseBody = responseEntity.getBody();
                responseObj = responseBody;
                log.info("CalloutService.saveTask：" + responseBody.toJSONString());
                String returnCode = responseBody.getString("returnCode");
                String returnMessage = responseBody.getString("returnMessage");
                map.put("returnCode", returnCode);
                map.put("returnMessage", returnMessage);
                map.put("rtnCode", returnCode);
                map.put("rtnMsg", returnMessage);
                if ("0".equals(returnCode)) {
                    JSONObject bean = responseBody.getJSONObject("bean");
                    if (bean != null) {
                        String re_entId = bean.getString("entId");
                        String re_taskId = bean.getString("taskId");
                        map.put("entId", re_entId);
                        map.put("taskId", re_taskId);
                        JSONArray taskDeResults = bean.getJSONArray("taskDeResults");
                        if (taskDeResults != null) {
                            map.put("taskDeResults", taskDeResults);
                        }
                    }
                } else {
                    rtnCode = "1";
                    rtnMsg = "failure";
                    map.put("rtnCode", rtnCode);
                    map.put("rtnMsg", rtnMsg);
                }
            } else {
                JSONObject responseBody = responseEntity.getBody();
                responseObj = responseBody;
                log.info("CalloutService.saveTask：" + responseBody.toJSONString());
                rtnCode = "1";
                rtnMsg = "failure";
                map.put("rtnCode", rtnCode);
                map.put("rtnMsg", rtnMsg);
            }

            // 处理请求返回 结束

            // 测试数据 开始
            /*
            String testResult =
                    "{\n" +
                    "    \"returnCode\": \"0\",\n" +
                    "    \"returnMessage\": \"\",\n" +
                    "    \"bean\": {\n" +
                    "        \"entId\": \"c9414be7f76c415c9cba7beeec9d2206\",\n" +
                    "        \"taskDeResults\": [\n" +
                    "            {\n" +
                    "                \"phone\": \"13056560964\",\n" +
                    "                \"taskdeId\": \"b298cc575ae24b62bcd22d733b11f1de\",\n" +
                    "                \"name\": \"马成文\",\n" +
                    "                \"state\": \"0\"\n" +
                    "            },\n" +
                    "            {\n" +
                    "                \"phone\": \"13056562367\",\n" +
                    "                \"taskdeId\": \"ccea843ecad2488a9e9149a9b5199a82\",\n" +
                    "                \"name\": \"罗桂清\",\n" +
                    "                \"state\": \"0\"\n" +
                    "            },\n" +
                    "            {\n" +
                    "                \"phone\": \"13056563099\",\n" +
                    "                \"taskdeId\": \"3e5db2eb97be42ef93e5a149316248b8\",\n" +
                    "                \"name\": \"杨纪刚\",\n" +
                    "                \"state\": \"0\"\n" +
                    "            }\n" +
                    "        ],\n" +
                    "        \"taskId\": \"5e540272b1294d4093db0fe980f66768\",\n" +
                    "        \"createDate\": \"2022-08-05 10:47:45\"\n" +
                    "    },\n" +
                    "    \"beans\": [],\n" +
                    "    \"object\": {}\n" +
                    "}";

            responseObj = JSONObject.parseObject(testResult);

            log.info("CalloutService.saveTask：" + responseObj.toJSONString());
            String returnCode = responseObj.getString("returnCode");
            String returnMessage = responseObj.getString("returnMessage");
            map.put("returnCode", returnCode);
            map.put("returnMessage", returnMessage);
            map.put("rtnCode", returnCode);
            map.put("rtnMsg", returnMessage);
            if ("0".equals(returnCode)) {
                JSONObject bean = responseObj.getJSONObject("bean");
                if (bean != null) {
                    String re_entId = bean.getString("entId");
                    String re_taskId = bean.getString("taskId");
                    map.put("entId", re_entId);
                    map.put("taskId", re_taskId);
                    JSONArray taskDeResults = bean.getJSONArray("taskDeResults");
                    if (taskDeResults != null) {
                        map.put("taskDeResults", taskDeResults);
                    }
                }
            } else {
                rtnCode = "1";
                rtnMsg = "failure";
                map.put("rtnCode", rtnCode);
                map.put("rtnMsg", rtnMsg);
            }
            */
            // 测试数据 结束

            try {
                // 记录接口调用结果
                WeInterfaceLog weInterfaceLog = new WeInterfaceLog();
                weInterfaceLog.setRequestUrl(SAVE_TASK);
                weInterfaceLog.setMethod("saveTask");
                weInterfaceLog.setRequestDetail(requestJson.toJSONString());
                if (responseObj == null) {
                    responseObj = new JSONObject();
                    responseObj.put("rtnCode", "-1");
                    responseObj.put("rtnMsg", "未获取到返回值");
                }
                weInterfaceLog.setResponseDetail(responseObj.toJSONString());
                insertWeInterfaceLog(weInterfaceLog);
            } catch (Exception e) {
                // e.printStackTrace();
                log.error("CalloutService.quickCreateFC -> insertWeInterfaceLog", e);
            }
        } catch (RestClientException e) {
            // e.printStackTrace();
            log.error("CalloutService.saveTask", e);
            rtnCode = "-1";
            rtnMsg = "error";
            map.put("rtnCode", rtnCode);
            map.put("rtnMsg", rtnMsg);
        } catch (Exception e) {
            log.error("CalloutService.saveTask", e);
            rtnCode = "-1";
            rtnMsg = "error";
            map.put("rtnCode", rtnCode);
            map.put("rtnMsg", rtnMsg);
        }

        return map;
    }

    /**
     * 缓存外呼Token
     * 目前token的有效期是后台参数定义，默认值是24*3600 秒，即token的有效期目前为24小时，开发者需要根据这个有效时间提前去刷新新token。
     *
     * @param token
     * @return
     * @throws Exception
     */
    @Override
    public Boolean setCalloutToken(String token) throws Exception {
        if (StringUtils.isNotBlank(token)) {
            return redisUtil.set(CALLOUT_TOKEN, token, 23 * 3600L); // 23小时过期
        }
        return Boolean.FALSE;
    }

    /**
     * 获取外呼Token
     *
     * @return
     * @throws Exception
     */
    @Override
    public String getCalloutToken() throws Exception {
        return redisUtil.getString(CALLOUT_TOKEN);
    }

    /**
     * 获取任务名称
     *
     * @return
     */
    public String getTaskName() {
        Timestamp thisTime = new Timestamp(System.currentTimeMillis());
        SimpleDateFormat sdf = new SimpleDateFormat(YYYYMMDDHHMMSS_FMT);
        String time = sdf.format(thisTime);
        String taskName = TASK_NAME + "_" + time;
        return taskName;
    }

    /**
     * 获取配置信息
     *
     * @param configCode
     * @return
     * @throws Exception
     */
    @Override
    public WeTaskConfig getWeTaskConfigByConfigCode(final String configCode) throws Exception {
        WeTaskConfig weTaskConfig = null;
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("configCode", configCode);
        List<WeTaskConfig> weTaskConfigList = weTaskConfigMapper.getWeTaskConfigList(params);
        if (weTaskConfigList != null && !weTaskConfigList.isEmpty()) {
            weTaskConfig = weTaskConfigList.get(0);
        }
        return weTaskConfig;
    }

    /**
     * 创建或获取话术
     *
     * @param productId
     * @return fcId 话术ID
     * @throws Exception
     */
    @Override
    public String createOrGetSpeechCraft(String productId) throws Exception {
        // 话术ID
        String fcId = null;
        WeSpeechCraft weSpeechCraft = getWeSpeechCraftByProductId(productId);
        if (weSpeechCraft != null) {
            // 对应产品已经创建过话术，直接返回话术ID
            fcId = weSpeechCraft.getFcId();
        } else {
            // 对应产品未创建话术，创建话术并保存，然后返回话术ID
            ProductInfo productInfo = productInfoMapper.selectById(productId);
            // 产品ID
            String fcProductId = productInfo.getProductId();
            // 产品类型
            String fcProductClass = productInfo.getProductClass();
            // 产品内容
            String fcProductContent = productInfo.getProductContent();

            // 外呼内容解析

            // 1、去掉闭环管理
            // String fcContext = fcProductContent.replace("【闭环管理】", "");
            String fcContext = fcProductContent;

            // 2、第一个句号结束前的内容，为外呼内容
            fcContext = fcContext.substring(0, fcContext.indexOf("。") + 1);

            fcContext += "详情请参阅预警短信，做好防范应对";

            String rtnCode = "";

            Timestamp thisTime = new Timestamp(System.currentTimeMillis());
            SimpleDateFormat sdf = new SimpleDateFormat(YYYYMMDDHHMMSS_FMT);
            String time = sdf.format(thisTime);
            String fcName = "雅安气象局" + time;
            Map<String, Object> result = createWeSpeechCraft(productId, fcName, fcContext);
            rtnCode = (String) result.get("rtnCode");
            weSpeechCraft = (WeSpeechCraft) result.get("weSpeechCraft");
            if ("0".equals(rtnCode) && weSpeechCraft != null) {
                fcId = weSpeechCraft.getFcId();
            }
        }
        return fcId;
    }

    // 话术基数 一个字符每个字，语音播放的时间：0.23-0.24秒（句号、逗号有关）
    private final static BigDecimal BASE_DURATION = new BigDecimal("0.22");

    /**
     * 获得话术时长
     * 外呼时长判断，按文字（包括标点）长度乘以基数；
     * 基数为：每个字，语音播放的时间：0.23-0.24秒（句号、逗号有关）
     *
     * @param fcContext
     * @return
     */
    public static Integer getFcContextDuration(final String fcContext, BigDecimal baseDuration) {
        Integer duration = Integer.valueOf("0");
        int fcContextLength = 0;
        if (StringUtils.isBlank(fcContext)) {
            return duration;
        }

        if (baseDuration == null) {
            baseDuration = BASE_DURATION;
        }

        // 计算字数，先去掉标点符号
        String tmpContext = fcContext.replaceAll("，", "").replaceAll("。", "")
                .replaceAll("、", "").replaceAll("：", "")
                .replaceAll("（", "").replaceAll("）", "")
                .replaceAll("；", "").replaceAll("-", "")
                .replaceAll("【", "").replaceAll("】", "");

        fcContextLength = tmpContext.length();
        BigDecimal b_Length = new BigDecimal(fcContextLength);
        BigDecimal b_duration = b_Length.multiply(baseDuration);
        b_duration.setScale(0, RoundingMode.FLOOR);
        duration = Integer.valueOf(b_duration.intValue());
        return duration;
    }

    /**
     * 创建一个新的话术
     *
     * @param productId
     * @param fcName
     * @param fcContext
     * @return
     */
    private Map<String, Object> createWeSpeechCraft(String productId, String fcName, String fcContext) throws Exception {
        Map<String, Object> result = new HashMap<String, Object>();

        WeSpeechCraft weSpeechCraft = null;

        // 获取token
        String token = getCalloutToken();
        if (StringUtils.isBlank(token)) {
            // 如果没有token了，就重新获取token
            Map<String, Object> tokenMap = sccestoken(USERNAME, API_KEY);
            String rtnCode = (String) tokenMap.get("rtnCode");
            String msgCode = (String) tokenMap.get("msgCode");
            if (rtnCode != null && msgCode != null && "0".equals(rtnCode) && "0".equals(msgCode)) {
                String t_Token = (String) tokenMap.get("token");
                // 如果获取成功，就缓存起来 23小时过期
                if (StringUtils.isNotBlank(t_Token)) {
                    token = t_Token;
                    // 缓存外呼调用token
                    setCalloutToken(token);
                }
            } else {
                result.put("rtnCode", "1");
                result.put("rtnMsg", "外呼失败");
                log.info("外呼失败，获取token失败");
                return result;
            }
        }

        // 创建话术
        Map<String, Object> resultMap = quickCreateFC(token, fcName, fcContext);
        String rtnCode = (String) resultMap.get("rtnCode");
        String rtnMsg = (String) resultMap.get("rtnMsg");

        // 如果接口返回token无效，就重新获取token
        if ("70001".equals(rtnCode)) {
            // 如果没有token了，就重新获取token
            Map<String, Object> tokenMap = sccestoken(USERNAME, API_KEY);
            String tokenRtnCode = (String) tokenMap.get("rtnCode");
            String tokenMsgCode = (String) tokenMap.get("msgCode");
            if (tokenRtnCode != null && tokenMsgCode != null && "0".equals(tokenRtnCode) && "0".equals(tokenMsgCode)) {
                token = (String) tokenMap.get("token");
                // 如果获取成功，就缓存起来 23小时过期
                if (StringUtils.isNotBlank(token)) {
                    // 缓存外呼调用token
                    setCalloutToken(token);
                }
                resultMap = quickCreateFC(token, fcName, fcContext);
                rtnCode = (String) resultMap.get("rtnCode");
                rtnMsg = (String) resultMap.get("rtnMsg");
            }
        }
        String fcId = "";
        String fcState = "";
        if ("0".equals(rtnCode)) {
            fcId = (String) resultMap.get("fcId");
            fcState = (String) resultMap.get("fcState");
        }
        if (StringUtils.isNotBlank(fcId)) {
            BigDecimal baseDuration = BASE_DURATION;
            WeTaskConfig weTaskConfig = getWeTaskConfigByConfigCode(ICalloutService.CONFIG_CODE.RECALL_BASE_DURATION);
            if (weTaskConfig != null) {
                baseDuration = new BigDecimal(weTaskConfig.getConfigValue());
            }
            Integer duration = getFcContextDuration(fcContext, baseDuration);
            weSpeechCraft = new WeSpeechCraft();
            weSpeechCraft.setFcId(fcId);
            weSpeechCraft.setFcName(fcName);
            weSpeechCraft.setFcContent(fcContext);
            weSpeechCraft.setDuration(duration);
            weSpeechCraft.setProductId(productId);
            weSpeechCraft.setCreateTime(new Date());
            int i = 0;
            try {
                saveWeSpeechCraft(weSpeechCraft);
            } catch (Exception e) {
                // e.printStackTrace();
                log.error("createWeSpeechCraft.saveWeSpeechCraft", e);
            }
            if (i > 0) {
                result.put("rtnCode", "0");
            } else {
                result.put("rtnCode", "1");
            }
            result.put("weSpeechCraft", weSpeechCraft);
        }
        return result;
    }

    /**
     * 保存话术信息
     *
     * @param weSpeechCraft
     * @return
     * @throws Exception
     */
    @Override
    public int saveWeSpeechCraft(WeSpeechCraft weSpeechCraft) throws Exception {
        int i = 0;
        i = weSpeechCraftMapper.insert(weSpeechCraft);
        return i;
    }

    /**
     * 获取话术信息
     *
     * @param fcId
     * @return
     * @throws Exception
     */
    @Override
    public WeSpeechCraft getWeSpeechCraftByKey(String fcId) throws Exception {
        WeSpeechCraft weSpeechCraft = null;
        weSpeechCraft = weSpeechCraftMapper.selectById(fcId);
        return weSpeechCraft;
    }

    /**
     * 根据产品ID获取话术
     *
     * @param productId
     * @return
     * @throws Exception
     */
    @Override
    public WeSpeechCraft getWeSpeechCraftByProductId(String productId) throws Exception {
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("productId", productId);
        WeSpeechCraft weSpeechCraft = null;
        List<WeSpeechCraft> weSpeechCraftList = weSpeechCraftMapper.getWeSpeechCraftByProductId(params);
        if (weSpeechCraftList != null && !weSpeechCraftList.isEmpty()) {
            weSpeechCraft = weSpeechCraftList.get(0);
        }
        return weSpeechCraft;
    }

    /**
     * 新增接口调用记录
     *
     * @param weInterfaceLog
     * @return
     * @throws Exception
     */
    @Override
    public int insertWeInterfaceLog(WeInterfaceLog weInterfaceLog) throws Exception {
        int i = 0;
        weInterfaceLog.setCreateTime(new Date());
        i = weInterfaceLogMapper.insert(weInterfaceLog);
        return i;
    }

    /**
     * 批量外呼用户
     *
     * @param fcId     话术ID
     * @param userList 用户列表
     * @return
     * @throws Exception
     */
    @Override
    public Map<String, Object> callUserList(String fcId, List<CalloutUser> userList) throws Exception {
        Map<String, Object> result = new HashMap<String, Object>();

        // 获取token
        String token = getCalloutToken();
        if (StringUtils.isBlank(token)) {
            // 如果没有token了，就重新获取token
            Map<String, Object> tokenMap = sccestoken(USERNAME, API_KEY);
            String rtnCode = (String) tokenMap.get("rtnCode");
            String msgCode = (String) tokenMap.get("msgCode");
            if (rtnCode != null && msgCode != null && "0".equals(rtnCode) && "0".equals(msgCode)) {
                String t_Token = (String) tokenMap.get("token");
                // 如果获取成功，就缓存起来 23小时过期
                if (StringUtils.isNotBlank(t_Token)) {
                    token = t_Token;
                    // 缓存外呼调用token
                    setCalloutToken(token);
                }
            } else {
                result.put("rtnCode", "1");
                result.put("rtnMsg", "外呼失败");
                log.info("外呼失败，获取token失败");
                return result;
            }
        }

        // 外呼次数 人工外呼只呼1次
        Integer recallCount = Integer.valueOf("1");
        /*WeTaskConfig weTaskConfig1 = getWeTaskConfigByConfigCode(ICalloutService.CONFIG_CODE.RECALL_COUNT);
        if (weTaskConfig1 != null) {
            try {
                recallCount = Integer.valueOf(weTaskConfig1.getConfigValue());
            } catch (NumberFormatException e) {
                // e.printStackTrace();
                recallCount = Integer.valueOf("2");
            }
        }*/

        // 外呼频率 默认2分钟
        Integer recallInterval = Integer.valueOf("2");
        WeTaskConfig weTaskConfig2 = getWeTaskConfigByConfigCode(ICalloutService.CONFIG_CODE.RECALL_INTERVAL);
        if (weTaskConfig2 != null) {
            try {
                recallInterval = Integer.valueOf(weTaskConfig2.getConfigValue());
            } catch (NumberFormatException e) {
                // e.printStackTrace();
                recallInterval = Integer.valueOf("2");
            }
        }

        // 获取外呼话术
        WeSpeechCraft weSpeechCraft = getWeSpeechCraftByKey(fcId);

        // 获取产品信息
        String productId = weSpeechCraft.getProductId();

        ProductInfo productInfo = productInfoMapper.selectById(productId);

        // 外显号码 默认外呼号码
        String outCallers = OUT_CALLERS_01;
        String productClass = productInfo.getProductClass();
        if ("山洪灾害".equals(productClass)) {
            outCallers = OUT_CALLERS_01;
        }
        if ("地质灾害".equals(productClass) || "降水短临".equals(productClass)) {
            outCallers = OUT_CALLERS_02;
        }

        // 外呼任务执行
        Map<String, Object> callResultMap = saveTask(token, fcId, recallCount, recallInterval, outCallers, userList);

        String rtnCode = (String) callResultMap.get("rtnCode");
        String rtnMsg = (String) callResultMap.get("rtnMsg");

        // 如果接口返回token无效，就重新获取token
        if ("70001".equals(rtnCode)) {
            // 如果没有token了，就重新获取token
            Map<String, Object> tokenMap = sccestoken(USERNAME, API_KEY);
            String tokenRtnCode = (String) tokenMap.get("rtnCode");
            String tokenMsgCode = (String) tokenMap.get("msgCode");
            if (tokenRtnCode != null && tokenMsgCode != null && "0".equals(tokenRtnCode) && "0".equals(tokenMsgCode)) {
                token = (String) tokenMap.get("token");
                // 如果获取成功，就缓存起来 23小时过期
                if (StringUtils.isNotBlank(token)) {
                    // 缓存外呼调用token
                    setCalloutToken(token);
                }
                callResultMap = saveTask(token, fcId, recallCount, recallInterval, outCallers, userList);
                rtnCode = (String) callResultMap.get("rtnCode");
                rtnMsg = (String) callResultMap.get("rtnMsg");
            }
        }
        // 记录外呼结果
        if ("0".equals(rtnCode)) {
            String entId = (String) callResultMap.get("entId");
            String taskId = (String) callResultMap.get("taskId");
            String taskName = (String) callResultMap.get("taskName");
            // 新增外呼子任务信息
            JSONArray taskDeResults = (JSONArray) callResultMap.get("taskDeResults");
            if (taskDeResults != null && taskDeResults.size() > 0) {
                for (int i = 0; i < taskDeResults.size(); i++) {
                    JSONObject taskDe = taskDeResults.getJSONObject(i);
                    if (taskDe != null) {
                        ManualTaskDetail manualTaskDetail = new ManualTaskDetail();
                        String taskdeId = taskDe.getString("taskdeId");
                        String phone = taskDe.getString("phone");
                        Integer state = taskDe.getInteger("state");
                        manualTaskDetail.setTaskId(taskId); // 任务ID
                        manualTaskDetail.setTaskName(taskName);//任务名称
                        manualTaskDetail.setTaskdeId(taskdeId);//任务名称
                        manualTaskDetail.setEntId(entId);
                        manualTaskDetail.setFcId(fcId);
                        manualTaskDetail.setProductId(productId);
                        manualTaskDetail.setCallee(phone); // 被叫号码
                        manualTaskDetail.setState(state); // 待呼
                        manualTaskDetail.setFeedback(Integer.valueOf("0")); // 0未反馈 1已反馈
                        manualTaskDetail.setFeedbackTime(null); // 反馈时间
                        manualTaskDetail.setCreateTime(new Date());
                        manualTaskDetailService.save(manualTaskDetail);
                    }
                }
            }
        }

        result.put("rtnCode", rtnCode);
        result.put("rtnMsg", rtnMsg);

        return result;
    }
}
