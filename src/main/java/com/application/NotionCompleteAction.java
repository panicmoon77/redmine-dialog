package com.application;

import com.mysql.cj.util.StringUtils;
import com.redmineapi.bean.Tracker;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.*;

public class NotionCompleteAction {

    public static void registRemineTask(){
        try {

            // 다이어로그에 선택된 프로젝트를 기준으로 배치를 구동한다
            RedmineDialog dialog = new RedmineDialog(null,null);

            String parameter = Constants.ISSUE_PROJECT?
                    "{\"filter\":{\"property\":\"상태\",\"select\":{\"equals\":\""+ Constants.COMPLETE_STATE +"\"}}}" :
                    "{\"filter\":{\"property\":\"상태\",\"multi_select\":{\"contains\":\""+ Constants.COMPLETE_STATE +"\"}}}";

            // 완료 대상 페이지 리스트 조회
            String pageListResponse = call (Constants.SEARCH_PAGE_LIST , "POST" , parameter );

            JSONObject pageList = new JSONObject(pageListResponse);
            JSONArray listResults = pageList.getJSONArray("results");
            for ( Object listObj : listResults) {

                JSONObject list = (JSONObject) listObj;
                String projectId = RedmineDialog.selectedProjectId;
                String pageId = list.getString("id");
                String link = list.getString("url");

                // 새로운 그룹으로 이전
                Date today = new Date();
                SimpleDateFormat simple = new SimpleDateFormat("yy년M월W주");
                String mow =  simple.format(today);
                String changeParameter = Constants.ISSUE_PROJECT ?
                        "{\"properties\":{\"상태\":{\"select\":{\"name\":\"" + mow + "\"}}}}":
                        "{\"properties\":{\"상태\":{\"multi_select\":[{\"name\":\"" + mow + "\"}]}}}";

                String changeGroup = call (Constants.CHANGE_GROUP.replace(Constants.PAGE_ID , pageId) , "PATCH" , changeParameter ) ;

                JSONObject prop = list.getJSONObject("properties");
                ListModelDTO dto = new ListModelDTO();

                String start = Constants.ISSUE_PROJECT ?
                        prop.getJSONObject("작성일시").getString("created_time").substring(0,10):
                        prop.getJSONObject("작성일시").getJSONObject("date").getString("start");
                String end = prop.getJSONObject("완료일시").getJSONObject("date").getString("start");
                String[] startAr = start != null ? start.split("\\-") : new String[0];
                String[] endAr = end != null ? end.split("\\-") : new String[0];
                Date created = new Date();
                Date dueto  = new Date();
                if ( startAr.length > 2 ) {
                    created.setYear(Integer.parseInt(startAr[0]) - 1900);
                    created.setMonth(Integer.parseInt(startAr[1]) - 1);
                    created.setDate(Integer.parseInt(startAr[2]));
                }
                if ( endAr.length > 2 ) {
                    dueto.setYear(Integer.parseInt(endAr[0])-1900);
                    dueto.setMonth(Integer.parseInt(endAr[1]) - 1);
                    dueto.setDate(Integer.parseInt(endAr[2]));
                }
                // 페이지아이디
                dto.setPageId(pageId);
                // 상태
                dto.setStatus(dialog.getStatus().get(projectId).get( Constants.ISSUE_PROJECT ? "완료" : "DONE"));
                // 우선순위
                dto.setPriority(dialog.getPriority().get(projectId).get( Constants.ISSUE_PROJECT ?
                        prop.getJSONObject("우선순위").getJSONObject("select").getString("name")
                        : "1.필수"));
                // 범주
                String category = prop.getJSONObject("범주").getJSONObject("select").getString("name");
                dto.setCategory(dialog.getCategory().get(projectId).get(category));
                // 작업유형 or 결함유형
                dto.setTask(prop.getJSONObject( Constants.ISSUE_PROJECT ? "결함유형" : "작업유형" ).get("select").toString().equals("null") ?
                        null :
                        prop.getJSONObject( Constants.ISSUE_PROJECT ? "결함유형" : "작업유형" ).getJSONObject("select").getString("name"));

                // 담당자
                String user = ((JSONObject) prop.getJSONObject("담당자").getJSONArray("people").get(0)).getString("name");
                String redmineCreateBy = "";
                if ( Constants.ISSUE_PROJECT ) {
                    String createdBy = prop.getJSONObject("작성자").getJSONObject("created_by").getString("name");
                    if ( !StringUtils.isNullOrEmpty(createdBy) ) {
                        redmineCreateBy = NotionUser.fromName(createdBy).toString();
                    }
                }

                dto.setUser(dialog.getUser().get(projectId).get(NotionUser.fromName(user).toString()));
                // 시작일시
                dto.setCreated(created);
                // 종료일시
                dto.setDueto(dueto);

                // 페이지 제목 조회
                String pageResponse = call (Constants.SEARCH_PAGE.replace(Constants.PAGE_ID , pageId) , "GET");

                JSONObject page = new JSONObject(pageResponse);
                JSONObject pageProp = page.getJSONObject("properties");
                String title = ((JSONObject) pageProp.getJSONObject(Constants.ISSUE_PROJECT ? "Projects" : "이름").getJSONArray("title").get(0)).getString("plain_text");
                String cleanTitle = title.replaceAll("(\\#[0-9]+)(\\s)" , "" );
                String refNo = title.substring( 0 , title.length() - cleanTitle.length() ).replaceAll("#","");

                dto.setSubject(cleanTitle);
                if(refNo.trim().length() > 0 ) {
                    dto.setRefTask(Integer.parseInt(refNo.trim()));
                }

                // 컨텐츠 조회
                StringBuffer sb = new StringBuffer();
                String contentResponse = call (Constants.SEARCH_PAGE_CONTENT.replace(Constants.PAGE_ID , pageId) , "GET");
                JSONObject contents = new JSONObject(contentResponse);
                JSONArray contentResults = contents.getJSONArray("results");
                List<String> images = new ArrayList<>();
                List<String> files = new ArrayList<>();

                setBody(sb, contentResults, images, files , "");

                https://www.notion.so/plgrim-rnddesk/f2f5a4f4c7c4477b99c5080ac6c60c10
                sb.append("<p><a href='"+link+"'>[노션일감 조회]</a></p>");
                dto.setContents(sb.toString());

                try {
                    if ( changeGroup.length() > 10) {

                        Integer taskId = RedmineAction.modify(
                                new Tracker().setId( dialog.getKinds().get(RedmineDialog.selectedProjectId).get("TASK") ),
                                null, // 일감번호
                                dto.getStatus(), //상태
                                dto.getPriority(), //우선순위
                                dto.getCategory(),// 범주
                                dto.getTask() != null ? dto.getTask() : null, // 작업유형
                                dto.getUser(), // 담당자
                                dto.getSubject(), // 제목
                                dto.getContents(),// 내용
                                dto.getCreated(),// 시작일시
                                dto.getDueto(),//종료일시
                                RedmineDialog.진척률변환("DONE"),
                                dto.getRefTask(), //연결일감
                                dto.getProject(),// 프로젝트번호
                                Map.of("images" , images , "files" , files),
                                null,
                                redmineCreateBy
                        );

                        if ( taskId != null ) {
                            String issueParameter = "{\"properties\":{\"일감\":{\"url\":\"http://pms.plgrim.com/issues/"+ taskId +"\"}}}";
                            call (Constants.CHANGE_GROUP.replace(Constants.PAGE_ID , pageId) , "PATCH" , issueParameter ) ;
                        }
                    }
                } catch (Exception e) {

                    String restoreParameter = Constants.ISSUE_PROJECT ?
                            "{\"properties\":{\"상태\":{\"select\":{\"name\":\"완료\"}}}}":
                            "{\"properties\":{\"상태\":{\"multi_select\":[{\"name\":\"완료\"}]}}}";

                    call (Constants.CHANGE_GROUP.replace(Constants.PAGE_ID , pageId) , "PATCH" , restoreParameter ) ;
                    System.out.println("일감등록에 실패하였습니다.");
                }
            }
        } catch (Exception e) {
        }
    }

    public static void setBody(StringBuffer sb, JSONArray contentResults, List<String> images, List<String> files , String indent) {
        if ( contentResults != null && contentResults.length() > 0) {
            String currentIndent = indent;
            int idt = ( indent.length() / 10 );
            int index = 1;
            for ( Object contentObj : contentResults) {
                JSONObject content = (JSONObject) contentObj;
                //코드
                try {
                    if ( content.getJSONObject("code") != null ) {
                        for ( Object codeObj : content.getJSONObject("code").getJSONArray("text") ) {
                            JSONObject code = (JSONObject) codeObj;
                            String[] array = code.getString("plain_text").split("\n");
                            Arrays.stream(array).forEach(e -> sb.append("<p>").append(e).append("</p>") );
                        }
                    }
                } catch(Exception e) {}
                // 똥그라미
                try {
                    String[] bullet = {"●","○","■","□","◆","◇" };
                    if ( content.getJSONObject("bulleted_list_item") != null ) {
                        for ( Object paragraphObj : content.getJSONObject("bulleted_list_item").getJSONArray("text") ) {
                            JSONObject paragraph = (JSONObject) paragraphObj;
                            sb.append("<p> " + currentIndent + " " + bullet[idt] + " ").append(paragraph.getString("plain_text")).append("</p>");
                        }
                    }
                } catch(Exception e) {}
                // 세모
                try {
                    if ( content.getJSONObject("toggle") != null ) {
                        String toggle = content.getBoolean("has_children") ? " ▼ " : " ▶ ";
                        for ( Object paragraphObj : content.getJSONObject("toggle").getJSONArray("text") ) {
                            JSONObject paragraph = (JSONObject) paragraphObj;
                            sb.append("<p> " + currentIndent + toggle).append(paragraph.getString("plain_text")).append("</p>");
                        }
                    }
                } catch(Exception e) {}
                // 번호
                try {
                    String[] number = {".",")",">","]" };
                    if ( content.getJSONObject("numbered_list_item") != null ) {
                        for ( Object paragraphObj : content.getJSONObject("numbered_list_item").getJSONArray("text") ) {
                            JSONObject paragraph = (JSONObject) paragraphObj;
                            sb.append("<p> " + currentIndent + " " + (index++) + number[idt] + " " ).append(paragraph.getString("plain_text")).append("</p>");
                        }
                    }
                } catch(Exception e) {}
                // 콜아웃
                try {
                    if ( content.getJSONObject("callout") != null ) {
                        for ( Object paragraphObj : content.getJSONObject("callout").getJSONArray("text") ) {
                            JSONObject paragraph = (JSONObject) paragraphObj;
                            sb.append("<p> ※ ").append(paragraph.getString("plain_text")).append("</p>");
                        }
                    }
                } catch(Exception e) {}
                //본문
                try {
                    if ( content.getJSONObject("paragraph") != null ) {
                        for ( Object paragraphObj : content.getJSONObject("paragraph").getJSONArray("text") ) {
                            JSONObject paragraph = (JSONObject) paragraphObj;
                            sb.append("<p>").append(paragraph.getString("plain_text")).append("</p>");
                        }
                    }
                } catch(Exception e) {}
                //헤더
                for ( int i = 1 ; i <= 3 ; i++ ) {
                    try {
                        if ( content.getJSONObject("heading_"+i) != null ) {
                            for ( Object paragraphObj : content.getJSONObject("heading_"+i).getJSONArray("text") ) {
                                JSONObject paragraph = (JSONObject) paragraphObj;
                                sb.append("<p>").append(paragraph.getString("plain_text")).append("</p>");
                            }
                        }
                    } catch(Exception e) {}
                }
                //할일리스트
                try {
                    if ( content.getJSONObject("to_do") != null ) {
                        for ( Object todoObj : content.getJSONObject("to_do").getJSONArray("text") ) {
                            String completed = content.getJSONObject("to_do").get("checked").toString();
                            JSONObject todo = (JSONObject) todoObj;
                            sb.append("<p>").append(completed.equals("true") ? "■ " : "□ ").append(todo.getString("plain_text")).append("</p>");
                        }
                    }
                } catch(Exception e) {}
                //이미지
                try {
                    if ( content.getJSONObject("image") != null ) {
                        images.add(content.getJSONObject("image").getJSONObject("file").getString("url"));
                    }
                } catch (Exception e ) {}
                // 파일
                try {
                    if ( content.getJSONObject("file") != null ) {
                        files.add(content.getJSONObject("file").getJSONObject("file").getString("url"));
                    }
                } catch (Exception e ) {}


                if ( content.getBoolean("has_children") ) {
                    String childContentResponse = call (Constants.SEARCH_PAGE_CONTENT.replace(Constants.PAGE_ID , content.getString("id")) , "GET");
                    JSONObject childContents = new JSONObject(childContentResponse);
                    JSONArray childContentResults = childContents.getJSONArray("results");
                    setBody(sb , childContentResults , images , files , currentIndent + "&nbsp;&nbsp;");
                }
            }
        }
    }

    public static String call( String targetUrl , String  method , String... parameter) {

        try{
            URL url = new URL(targetUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();

            connection.setRequestMethod(method);
            connection.setConnectTimeout(3000);
            connection.setRequestProperty("Authorization", Constants.NOTION_API_TOKEN);
            connection.setRequestProperty("Notion-Version", Constants.NOTION_API_VER);
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setDoOutput(true);
            connection.setInstanceFollowRedirects(false);

            if ( parameter != null && parameter.length > 0 ) {
                OutputStream os = connection.getOutputStream();
                try {
                    byte request_data[] = parameter[0].getBytes("utf-8");
                    os.write(request_data);
                } catch(Exception e) {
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

        } catch(Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
