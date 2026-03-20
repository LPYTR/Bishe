package com.asiainfo.yaqxfw.service;

import com.asiainfo.yaqxfw.entity.CalloutUser;
import com.asiainfo.yaqxfw.entity.WeInterfaceLog;
import com.asiainfo.yaqxfw.entity.WeSpeechCraft;
import com.asiainfo.yaqxfw.entity.WeTaskConfig;

import java.util.List;
import java.util.Map;

/**
 * 外呼服务类 接口
 */

public interface ICalloutService {

    /**
     * 外呼配置数据
     */
    public interface CONFIG_CODE {
        // 重呼次数
        public final static String RECALL_COUNT = "RECALL_COUNT";

        // 重呼频率
        public final static String RECALL_INTERVAL = "RECALL_INTERVAL";

        // 首次外呼延迟时间 对于地质和山洪气象
        public final static String RECALL_DELAYTIME_TYPE1_FIRST = "RECALL_DELAYTIME_TYPE1_FIRST";

        // 首次外呼延迟时间 降水短临
        public final static String RECALL_DELAYTIME_TYPE2_FIRST = "RECALL_DELAYTIME_TYPE2_FIRST";

        // 二次外呼延迟时间 对于地质和山洪气象
        public final static String RECALL_DELAYTIME_TYPE1_SECOND = "RECALL_DELAYTIME_TYPE1_SECOND";

        // 二次外呼延迟时间 降水短临
        public final static String RECALL_DELAYTIME_TYPE2_SECOND = "RECALL_DELAYTIME_TYPE2_SECOND";

        // 外呼时长基数配置
        public final static String RECALL_BASE_DURATION = "RECALL_BASE_DURATION";
    }

    /**
     * token接口
     * @param username 用户姓名 支持坐席手机号、邮箱、工号
     * @param apiKey 密钥
     * @return
     * @throws Exception
     */
    public Map<String, Object> sccestoken(String username, String apiKey) throws Exception;

    /**
     * 创建话术
     * @param token
     * @param fcName
     * @param context
     * @return
     * @throws Exception
     */
    public Map<String, Object> quickCreateFC(String token, String fcName, String context) throws Exception;

    /**
     * 创建外呼任务
     * @param token
     * @param fcId
     * @param recallCount
     * @param recallInterval
     * @param outCallers
     * @param userList
     * @return
     * @throws Exception
     */
    public Map<String, Object> saveTask(
            String token, String fcId, Integer recallCount, Integer recallInterval, String outCallers,
            List<CalloutUser> userList) throws Exception;

    /**
     * 缓存外呼Token
     * @param token
     * @return
     * @throws Exception
     */
    public Boolean setCalloutToken(String token) throws Exception;

    /**
     * 获取外呼Token
     * @return
     * @throws Exception
     */
    public String getCalloutToken() throws Exception;

    /**
     * 获取配置信息
     * @param configCode
     * @return
     * @throws Exception
     */
    public WeTaskConfig getWeTaskConfigByConfigCode(final String configCode) throws Exception;

    /**
     * 创建或获取话术
     * @param productId 产品ID
     * @return fcId 话术ID
     * @throws Exception
     */
    public String createOrGetSpeechCraft(String productId) throws Exception;

    /**
     * 保存话术信息
     * @param weSpeechCraft
     * @return
     * @throws Exception
     */
    public int saveWeSpeechCraft(WeSpeechCraft weSpeechCraft) throws Exception;

    /**
     * 获取话术信息
     * @param fcId
     * @return
     * @throws Exception
     */
    public WeSpeechCraft getWeSpeechCraftByKey(String fcId) throws Exception;

    /**
     * 根据产品ID获取话术
     * @param productId
     * @return
     * @throws Exception
     */
    public WeSpeechCraft getWeSpeechCraftByProductId(String productId) throws Exception;

    /**
     * 新增接口调用记录
     * @param weInterfaceLog
     * @return
     * @throws Exception
     */
    public int insertWeInterfaceLog(WeInterfaceLog weInterfaceLog) throws Exception;

    /**
     * 批量外呼用户
     * @param fcId 话术ID
     * @param userList 用户列表
     * @return
     * @throws Exception
     */
    public Map<String, Object> callUserList(String fcId, List<CalloutUser> userList) throws Exception;
}
