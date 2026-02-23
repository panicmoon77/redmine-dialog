package com.application;

import java.util.Date;

public class ListModelDTO {

    private String pageId;    // 노션페이지주소
    private Integer project;  // 프로젝트번호
    private Integer id;       // 일감번호
    private Integer refTask;  // 상위일감번호
    private Integer status;   // 상태
    private Integer priority; // 중요도
    private Integer category; // 범주
    private String task;      // 작업유형 // 결함유형
    private String kinds;     // 트래커 (유저스토리,테스크등..)
    private Integer user;    // 담당자
    private Date created;    // 시작일시
    private Date dueto;      // 종료일시
    private String subject;  // 제목
    private String contents; // 내용

    private String createdBy;  // 작성자 (내용 본문에 기재함)

    public String getPageId() {
        return pageId;
    }

    public void setPageId(String pageId) {
        this.pageId = pageId;
    }

    public Integer getProject() {
        return project;
    }

    public void setProject(Integer project) {
        this.project = project;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getRefTask() {
        return refTask;
    }

    public void setRefTask(Integer refTask) {
        this.refTask = refTask;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Integer getPriority() {
        return priority;
    }

    public void setPriority(Integer priority) {
        this.priority = priority;
    }

    public Integer getCategory() {
        return category;
    }

    public void setCategory(Integer category) {
        this.category = category;
    }

    public String getTask() {
        return task;
    }

    public void setTask(String task) {
        this.task = task;
    }

    public String getKinds() {
        return kinds;
    }

    public void setKinds(String kinds) {
        this.kinds = kinds;
    }

    public Integer getUser() {
        return user;
    }

    public void setUser(Integer user) {
        this.user = user;
    }

    public Date getCreated() {
        return created;
    }

    public void setCreated(Date created) {
        this.created = created;
    }

    public Date getDueto() {
        return dueto;
    }

    public void setDueto(Date dueto) {
        this.dueto = dueto;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getContents() {
        return contents;
    }

    public void setContents(String contents) {
        this.contents = contents;
    }
}

