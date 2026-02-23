package com.application;
public class Constants {

    public static boolean ISSUE_PROJECT = false;
    public static boolean BATCH = true;
    public static String VERSION = " v2.6";
    public static String TITLE = ( ISSUE_PROJECT ? "레드마인 이슈관리" : "레드마인 일감관리" ) + VERSION;
    public static String HOST = "http://pms.plgrim.com";
    public static String API_KEY = "";
    // SPRING 23 , COMUS 33 , COMUS_ISSUE 34
    public static String PROJECT_ID = ( ISSUE_PROJECT ? "34" : "33" );
    public static String NOTION_API_VER = "2021-08-16";
    public static String NOTION_API_TOKEN = "";
    public static String NOTION_DATABASE_ID = "";
    public static String NOTION_ISSUE_DATABASE_ID = "";
    public static String NOTION_API_URL = "https://api.notion.com/v1";
    public static String SEARCH_PAGE_LIST = NOTION_API_URL + "/databases/" + ( ISSUE_PROJECT ? NOTION_ISSUE_DATABASE_ID : NOTION_DATABASE_ID ) + "/query";
    public static String SEARCH_PAGE = NOTION_API_URL + "/pages/{pageId}";
    public static String SEARCH_PAGE_CONTENT = NOTION_API_URL + "/blocks/{pageId}/children";
    public static String CHANGE_GROUP = NOTION_API_URL + "/pages/{pageId}";
    public static String PAGE_ID = "{pageId}";
    public static String COMPLETE_STATE = "완료";
    public static String PROCESSING_STATE = "진행 중";
    public static String CRON_SCHEDULE = "*/30 * * * * ?";


}

