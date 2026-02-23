package com.application;

import com.mysql.cj.util.StringUtils;
import com.redmineapi.IssueManager;
import com.redmineapi.RedmineManager;
import com.redmineapi.RedmineManagerFactory;
import com.redmineapi.bean.*;
import org.apache.commons.io.FileUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

public class RedmineAction {

    public static Issue find(Integer issueId) throws Exception {
        IssueManager issueManager = RedmineManagerFactory.createWithApiKey(Constants.HOST, Constants.API_KEY).getIssueManager();
        return issueManager.getIssueById(issueId);
    }

    public static List<Issue> search(String subject , String id , Integer queryId) throws Exception {
        List<Issue> issueList = new ArrayList<>();
        String projectId = ( id == null || "".equals(id) ) ? Constants.PROJECT_ID : id;
        IssueManager issueManager = RedmineManagerFactory.createWithApiKey(Constants.HOST, Constants.API_KEY).getIssueManager();
        List<Issue> issues = issueManager.getIssues(projectId, queryId);
        for (Issue issue : issues) {
            if ( issue.getSubject().contains(subject) ) {
                issueList.add(issue);
            }
        }
        return issueList;
    }

    /**
     * Modify.
     *
     * @param tracker     the tracker
     * @param id          the id
     * @param status      the status
     * @param priority    the priority
     * @param category    the category
     * @param task        the task
     * @param user        the user
     * @param subject     the subject
     * @param description the description
     * @param startDt     the start dt
     * @param endDt       the end dt
     * @param doneRatio   the done ratio
     * @param parentId    the parent id
     * @param projectId   the project id
     */
    public static Integer modify(Tracker tracker , Integer id , Integer status , Integer priority , Integer category , String task , Integer user , String subject , String description , Date startDt , Date endDt , Integer doneRatio , Integer parentId , Integer projectId , Map<String,List<String>> filePaths , List<java.io.File> files , String createdBy ) {
        Integer result = null;
        try{
            RedmineManager mgr = RedmineManagerFactory.createWithApiKey(Constants.HOST, Constants.API_KEY);
            if ( id != null && id > 0 ) {
                Issue issue = new Issue(mgr.getTransport(), projectId == null ? Integer.parseInt(Constants.PROJECT_ID) : projectId )
                        .setId(id)
                        .setProjectId(projectId)
                        .setTracker(tracker)
                         //19 (23) COMUS-MSA-X1.1
                         //20 (33) COMUS™-Tech-2.1
                        .setTargetVersion(new Version().setId(20)) // 19
                        .setStatusId(status)
                        .setPriorityId(priority)
                        .setAssigneeId(user)
                        .setSubject(subject)
                        .setDescription(description)
                        .setStartDate(startDt)
                        //.setCreatedOn(startDt)
                        .setDueDate(endDt)
                        //.setClosedOn(endDt)
                        .setDoneRatio(doneRatio)
                        .setParentId(parentId)
                        .setCategory(new IssueCategory(mgr.getTransport()).setId(category));

                if (!StringUtils.isNullOrEmpty(task)) {
                    issue.addCustomField(new CustomField().setId(Constants.ISSUE_PROJECT ? 10 : 9).setValue(task));
                }
                if (createdBy != null) {
                    if ( Constants.ISSUE_PROJECT ) {
                        issue.addCustomField(new CustomField().setId(11).setValue(createdBy));
                    }
                }
                issue.update();
            } else {
                Issue issue = new Issue(mgr.getTransport(), projectId == null ? Integer.parseInt(Constants.PROJECT_ID) : projectId )
                        .setProjectId(projectId == null ? Integer.parseInt(Constants.PROJECT_ID) : projectId )
                        .setTracker(tracker)
                         //19 (23) COMUS-MSA-X1.1
                         //20 (33) COMUS™-Tech-2.1
                        .setTargetVersion(new Version().setId(20))
                        .setStatusId(status)
                        .setPriorityId(priority)
                        .setAssigneeId(user)
                        .setSubject(subject)
                        .setDescription(description)
                        .setStartDate(startDt)
                        //.setCreatedOn(startDt)
                        .setDueDate(endDt)
                        //.setClosedOn(endDt)
                        .setDoneRatio(doneRatio)
                        .setParentId(parentId)
                        .setCategory(new IssueCategory(mgr.getTransport()).setId(category));
                if (!StringUtils.isNullOrEmpty(task)) {
                    issue.addCustomField(new CustomField().setId(Constants.ISSUE_PROJECT ? 10 : 9).setValue(task));
                }
                if (createdBy != null) {
                    if ( Constants.ISSUE_PROJECT ) {
                        issue.addCustomField(new CustomField().setId(11).setValue(createdBy));
                    }
                }

                Issue createdIssue = issue.create();
                Integer taskId = createdIssue.getId();

                // API 를 통한 파일 경로 첨부
                if ( filePaths != null  ) {
                    int i = 0;
                    for(String url : filePaths.get("images")){
                        String temp1 = url.substring( 0 , url.indexOf("?") );
                        String extention = temp1.substring(temp1.lastIndexOf("."));
                        java.net.URL u = new java.net.URL(url);
                        java.io.File file = new java.io.File("images_" + (i++) + extention);
                        FileUtils.copyURLToFile(u, file);

                        mgr.getAttachmentManager().addAttachmentToIssue(taskId ,file, "application/octet-stream");
                    }
                    int f = 0;
                    for(String url : filePaths.get("files")){
                        String temp1 = url.substring( 0 , url.indexOf("?") );
                        String extention = temp1.substring(temp1.lastIndexOf("."));

                        java.net.URL u = new java.net.URL(url);
                        java.io.File file = new java.io.File("file_" + (i++) + extention);
                        FileUtils.copyURLToFile(u, file);

                        mgr.getAttachmentManager().addAttachmentToIssue(taskId ,file, "application/octet-stream");
                    }
                }

                // 파일 선택 다이얼로그로 부터 첨부
                if ( files != null ) {
                    for ( java.io.File file : files ) {
                        mgr.getAttachmentManager().addAttachmentToIssue(taskId ,file, "application/octet-stream");
                    }
                }
                result = taskId;
            }
        } catch ( Exception e) {
            System.out.println("Issue Modification Error : " + subject + " : " + e.getMessage());
        }
        return result;
    }
}


