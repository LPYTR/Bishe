package com.asiainfo.yaqxfw.controller.iot;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;

@RestController
@RequestMapping("/getToken")
public class PostController {
    private HttpURLConnection openConnection(String urlString) throws IOException {
        URL url = new URL(urlString);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        return connection;
    }
    private String sendPost(String urlString) throws IOException {
        HttpURLConnection connection = openConnection(urlString);
        connection.setRequestMethod("POST");
        connection.setRequestProperty("Content-Type", "application/json");
        connection.setRequestProperty("User-Agent", "Java Client");
        connection.setDoOutput(true);

        String data = "{\"msg\":\"null\"}"; // 添加POST数据
        OutputStream outputStream = connection.getOutputStream();
        outputStream.write(data.getBytes());
        outputStream.flush();
        outputStream.close();

        int responseCode = connection.getResponseCode();
        try (InputStream inputStream = connection.getInputStream();
             BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream))) {
            String line;
            StringBuilder response = new StringBuilder();
            while ((line = bufferedReader.readLine()) != null) {
                response.append(line);
            }
            return response.toString();
        }
    }


    @GetMapping
    public String getToken(@RequestParam("username")String user) {
        String username = user;
        String url = "http://api.epext.com/api/v1.0/Auth/LoginApp?username="+username+"&password=123456";
        String response = null;
        try {
            response = sendPost(url);
            System.out.println("负氧离子请求的token: " + response);
            return response;
        } catch (IOException e) {
            e.printStackTrace();
        }
        return response;
    }
}

