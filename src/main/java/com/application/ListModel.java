package com.application;
import javax.swing.*;
import java.beans.JavaBean;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * The type List model.
 */
@JavaBean
public class ListModel extends AbstractListModel {
    /**
     * The Values.
     */
    List<Map<String,Object>> values = new ArrayList();

    public int getSize() {
        return values.size();
    }

    public Object getElementAt(int index) {
        Map<String,Object> result = values.get(index);
        String subject = "", user = "", status ="", created = "", dueto = "", contents ="", refTask = "" , category = "" , task = "" , kinds = "" , project = "" , id = "" , priority = "";
        String value = "";
        for ( Map.Entry entry : result.entrySet() ){
            try{
                value = entry.getValue() != null ? entry.getValue().toString() : "";
                if (entry.getKey().toString().endsWith("이름")) subject = value;
                if (entry.getKey().toString().endsWith("담당자")) user = value;
                if (entry.getKey().toString().endsWith("상태"))  status = value;
                if (entry.getKey().toString().endsWith("작성일시")) created = value;
                if (entry.getKey().toString().endsWith("완료일시")) dueto = value;
                if (entry.getKey().toString().endsWith("내용")) contents = value;
                if (entry.getKey().toString().endsWith("연결일감")) refTask = value;
                if (entry.getKey().toString().endsWith("범주")) category = value;
                if (entry.getKey().toString().endsWith("작업유형")) task = value;
                if (entry.getKey().toString().endsWith("업무유형")) kinds = value;
                if (entry.getKey().toString().endsWith("프로젝트번호")) project = entry.getValue() != null ? entry.getValue().toString() : "";
                if (entry.getKey().toString().endsWith("일감번호")) id = value;
                if (entry.getKey().toString().endsWith("중요도")) priority = value;
            } catch(Exception e) {
                System.out.println("필수값 누락 = " + value);
            }
        }
        String space = "                                                                                                                                                                                                                                                                           ";
        return subject + " 　 " +
                user + " 　 " + space + space +
                created + " 　 " +
                dueto + " 　 " +
                contents + " 　 " +
                refTask + " 　 " +
                category + " 　 " +
                task + " 　 " +
                kinds + " 　 " +
                project + " 　 " +
                id + " 　 " +
                status  + " 　 " +
                priority ;
    }

    /**
     * Update.
     *
     * @param data the data
     */
    public void update(List<Map<String,Object>> data) {
        if ( values != null && values.size() > 0 ) {
            values.clear();
        }
        values.addAll(data);
        fireContentsChanged(this, 0, values.size());
    }

    /**
     * Remove.
     */
    public void remove() {
        values.clear();
        fireContentsChanged(this, 0, values.size());
    }
}
