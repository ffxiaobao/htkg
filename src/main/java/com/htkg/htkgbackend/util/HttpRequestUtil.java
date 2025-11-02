package com.htkg.htkgbackend.util;


import lombok.extern.slf4j.Slf4j;


import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

import java.nio.charset.StandardCharsets;

@SuppressWarnings("deprecation")
@Slf4j
public class HttpRequestUtil {


    public static String sendPostRequest(String url, String requestBody) throws Exception {
        URL obj = new URL(url);
        HttpURLConnection con = (HttpURLConnection) obj.openConnection();

        // 设置请求类型为POST
        con.setRequestMethod("POST");

        // 添加请求头
        con.setRequestProperty("Content-Type", "application/json; utf-8");
        con.setRequestProperty("Accept", "application/json");

        // 设置是否允许写入
        con.setDoOutput(true);

        // 将请求体写入
        try (OutputStream os = con.getOutputStream()) {
            byte[] input = requestBody.getBytes(StandardCharsets.UTF_8);
            os.write(input, 0, input.length);
        }

        // 获取响应码
        int responseCode = con.getResponseCode();
        System.out.println("POST Response Code :: " + responseCode);
        // 读取响应体
        StringBuilder response = new StringBuilder();
        try (BufferedReader in = new BufferedReader(
                new InputStreamReader(con.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = in.readLine()) != null) {
                StringBuilder append = response.append(line);
            }
        }

        // 关闭连接
        con.disconnect();

        return response.toString();
    }

    public static String sendGetRequest(String url) throws Exception {
        URL obj = new URL(url);
        HttpURLConnection connection = (HttpURLConnection) obj.openConnection();

        // 设置请求方法
        connection.setRequestMethod("GET");

        // 获取响应码
        int responseCode = connection.getResponseCode();
        System.out.println("Response Code: " + responseCode);

        // 读取响应内容
        BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
        String inputLine;
        StringBuilder response = new StringBuilder();

        while ((inputLine = in.readLine()) != null) {
            response.append(inputLine);
        }
        in.close();

        return response.toString();

    }


//    public static void main(String[] args) {
//        try {
//            String url = "http://example.com/api/upload";
//            String requestBody = "{\"ret\":\"0\",\"msg\":\"\",\"requestId\":\"11218090909000021\",\"data\":{\"responseCode\":\"200\",\"responseMsg\":\"上传附件成功\",\"result\":{\"documentGroupId\":\"1676406112372396128\",\"fileId\":\"1688521338319b94cbb7403d84ff98dcd432d06d55934, dog.jpg\"}}}";
//            sendPostRequest(url, requestBody);
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }


}



