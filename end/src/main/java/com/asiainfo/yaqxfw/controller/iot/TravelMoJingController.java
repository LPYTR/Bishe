package com.asiainfo.yaqxfw.controller.iot;

import org.json.JSONArray;
import org.json.JSONObject;
import com.asiainfo.yaqxfw.util.MJAuthorization;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
public class TravelMoJingController {
    @RequestMapping("/api/v3/channel/RealTimeVideo")
    public String realTimeVideo(String orgId, String natType, String transType) {
        String url = "https://mojing.sctel.com.cn/api/v3/channel/RealTimeVideo/"+orgId+"?natType="+natType+"&transType="+transType+"";
        MJAuthorization m = new MJAuthorization("fpcmok8vpla13clrs8e2","zjMRxSW39BlRiEjqg9Nl");
        String authHeader = m.getHeader(); // 请替换为实际的访问令牌
        return sendGetRequestWithAuth(url, authHeader);
    }
    @RequestMapping("/api/v3/channel/listByOrgId")
    public String listByOrgId() {
        MJAuthorization m = new MJAuthorization("fpcmok8vpla13clrs8e2","zjMRxSW39BlRiEjqg9Nl");
        String authHeader = m.getHeader(); // 请替换为实际的访问令牌
        String url1 = "https://mojing.sctel.com.cn/api/v1/org/getOrgSonsByPid?pid=0";
        String s = sendGetRequestWithAuth(url1, authHeader);
        JSONObject jsonObject = new JSONObject(s);
        JSONArray dataArray = jsonObject.getJSONArray("data");
        JSONObject dataObject = dataArray.getJSONObject(0);
        String toiId = dataObject.getString("toiId");
        String url2 = "https://mojing.sctel.com.cn/api/v3/channel/listByOrgId?id="+toiId;
        return sendGetRequestWithAuth(url2, authHeader);
    }

    private String sendGetRequestWithAuth(String url, String authHeader) {
        String s = null;
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            s = "服务器出错，请联系后台管理员！";
            // 创建 GET 请求
            HttpGet httpGet = new HttpGet(url);
            // 设置鉴权头
            httpGet.setHeader("Authorization", authHeader);
            // 执行请求
            CloseableHttpResponse response = httpClient.execute(httpGet);
            try {
                // 获取响应实体
                HttpEntity entity = response.getEntity();
                if (entity != null) {
                    // 输出响应内容
                    s = EntityUtils.toString(entity);
                    System.out.println("Response content: " + s);
                }
                // 获取响应状态码
                System.out.println("Response status: " + response.getStatusLine().getStatusCode());
            } finally {
                response.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return s;
    }
}
