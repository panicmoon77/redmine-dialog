package com.application;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Date;

public class NotionDelayAction {

    public static void changeTaskGroup() {
        try {
            String parameter = "{\"filter\":{\"property\":\"상태\",\"multi_select\":{\"contains\":\"" + Constants.PROCESSING_STATE + "\"}}}";

            // 완료 대상 페이지 리스트 조회
            String pageListResponse = call(Constants.SEARCH_PAGE_LIST, "POST", parameter);

            JSONObject pageList = new JSONObject(pageListResponse);
            JSONArray listResults = pageList.getJSONArray("results");
            for (Object listObj : listResults) {

                JSONObject list = (JSONObject) listObj;
                JSONObject prop = list.getJSONObject("properties");
                if (!prop.getJSONObject("완료일시").get("date").equals(null)) {
                    String end = prop.getJSONObject("완료일시").getJSONObject("date").getString("start").substring(0, 10);
                    String[] endAr = end != null ? end.split("\\-") : new String[0];
                    Date dueto = new Date();
                    if (endAr.length > 2) {
                        dueto.setYear(Integer.parseInt(endAr[0]) - 1900);
                        dueto.setMonth(Integer.parseInt(endAr[1]) - 1);
                        dueto.setDate(Integer.parseInt(endAr[2]));
                    }
                    String pageId = list.getString("id");

                    SimpleDateFormat f = new SimpleDateFormat("yyyyMMdd");
                    // 완료일시가 현재시간보다 클때
                    if (dueto.compareTo(new Date()) < 0) {
                        String changeParameter = "{\"properties\":{\"상태\":{\"multi_select\":[{\"name\":\"지연\"}]}}}";
                        call(Constants.CHANGE_GROUP.replace(Constants.PAGE_ID, pageId), "PATCH", changeParameter);
                    }
                }

            }
        } catch (Exception e) {
        }
    }

    public static String call(String targetUrl, String method, String... parameter) {

        try {
            URL url = new URL(targetUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();

            connection.setRequestMethod(method);
            connection.setConnectTimeout(3000);
            connection.setRequestProperty("Authorization", Constants.NOTION_API_TOKEN);
            connection.setRequestProperty("Notion-Version", Constants.NOTION_API_VER);
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setDoOutput(true);
            connection.setInstanceFollowRedirects(false);

            if (parameter != null && parameter.length > 0) {
                OutputStream os = connection.getOutputStream();
                try {
                    byte request_data[] = parameter[0].getBytes("utf-8");
                    os.write(request_data);
                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    os.close();
                }
            }

            BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = in.readLine()) != null) {
                sb.append(line);
            }
            in.close();

            return sb.toString();

        } catch (Exception e) {
        }
        return null;
    }
}
