package com.application;
enum NotionUser {

    관리자("관리자" ,"" , ""),
        ;
    private String name;
    private String name1;
    private String name2;
    public String getName() { return name; }
    public String getName1() { return name1; }
    public String getName2() { return name2; }
    NotionUser(String name, String name1 , String name2) { this.name = name; this.name1 = name1; this.name2 = name2; }
    public static NotionUser fromName(String name){
        for ( NotionUser n : NotionUser.values() ) {
            if ( n.toString().equals(name) || n.getName().equals(name) || n.getName1().equals(name) || n.getName2().equals(name)) return n;
        }
        return null;
    }

}