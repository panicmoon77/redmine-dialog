package com.application;
import com.mysql.cj.util.StringUtils;
import com.redmineapi.bean.Issue;
import com.redmineapi.bean.Tracker;
import org.jdatepicker.impl.JDatePanelImpl;
import org.jdatepicker.impl.JDatePickerImpl;
import org.jdatepicker.impl.UtilDateModel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedReader;
import java.io.File;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.*;
import java.util.Map.Entry;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class RedmineDialog extends JDialog {

    public Map<String , Map<String,Integer>> category = new HashMap<>();
    public Map<String , Map<String,Integer>> kinds = new HashMap<>();
    public Map<String , Map<String,Integer>> priority = new HashMap<>();
    public Map<String , Map<String,Integer>> status = new HashMap<>();
    public Map<String , Map<String,Integer>> task = new HashMap<>();
    public Map<String , Map<String,Integer>> user = new HashMap<>();
    public Map<String , Map<String,Integer>> queries = new HashMap<>();
    public Map<String,Integer> project = new HashMap<>();

    public Map<String, Map<String, Integer>> getCategory() { return category; }
    public Map<String, Map<String, Integer>> getKinds() { return kinds; }
    public Map<String, Map<String, Integer>> getPriority() { return priority; }
    public Map<String, Map<String, Integer>> getStatus() { return status; }
    public Map<String, Map<String, Integer>> getTask() { return task; }
    public Map<String, Map<String, Integer>> getUser() { return user; }
    public Map<String, Map<String, Integer>> getQueries() { return queries; }

    public static String selectedProjectId;
    public static JList searchedList;
    public static JScrollPane searchedListPane;
    public static JScrollPane contentsPane;
    public static final JPanel 메인패널 = new JPanel();
    public static ButtonGroup 상태그룹 = new ButtonGroup();
    public static ButtonGroup 중요도그룹 = new ButtonGroup();
    public static ButtonGroup 업무유형그룹 = new ButtonGroup();
    public static ButtonGroup 범주그룹 = new ButtonGroup();
    public static ButtonGroup 담당자그룹 = new ButtonGroup();
    public static ButtonGroup 작업그룹 = new ButtonGroup();
    public static JTextField 프로젝트;
    public static JTextField 일감;
    public static JTextField 검색필드;
    public static JTextField 제목필드;
    public static JTextField 연결필드;
    public static UtilDateModel 시작일시;
    public static UtilDateModel 완료일시;
    public static JTextField 작업;
    public static JTextField 조회쿼리;
    public static JTextField 범위;
    public static JTextArea 내용필드;
    public static JButton 선택등록버튼;
    public static JButton 등록버튼;
    public static JButton 취소버튼;
    public static JButton 종료버튼;
    public static JButton 검색버튼;
    public static JButton 파일검색버튼;
    public static JButton 첨부파일버튼;
    public static String 조건번호;
    public static String 보고주차;

    public static JPanel 업무유형패널;
    public static JPanel 담당자패널1;
    public static JPanel 담당자패널2;
    public static JPanel 작업패널;
    public static JPanel 범주패널;
    public static JPanel 상태패널;
    public static JPanel 중요도패널;
    public static JPanel 버튼패널;
    public static JComboBox 프로젝트선택박스;
    public static JComboBox 쿼리선택박스;
    public static List<java.io.File> 첨부파일 = new ArrayList<>();

    ListModel listModel = new ListModel();
    Font font = new Font("돋움", Font.PLAIN, 12);
    Font smallfont = new Font("돋움", Font.PLAIN, 8);

    public RedmineDialog(String week , String search) {

        조건번호 = search;
        보고주차 = week;

        프로젝트설정();
        환경설정(Constants.PROJECT_ID);
        메인패널설정();
        검색(0,0.05);
        결과(1,4);
        상태(2,0.05);
        중요도(3,0.05);
        업무유형(4,0.05);
        범주(5,0.05);
        작업(6,0.05);
        담당자(7,0.05);
        제목(9,0.05);
        내용(10,2);

        버튼패널 = new JPanel();
        버튼패널.setLayout(new FlowLayout(FlowLayout.RIGHT));
        getContentPane().add(버튼패널, BorderLayout.SOUTH);

        작업 = new JTextField();
        작업.setColumns(10);
        작업.setVisible(false);
        버튼패널.add(작업);

        JLabel 프로젝트라벨 = new JLabel("선택프로젝트");
        프로젝트라벨.setFont(font);
        프로젝트 = new JTextField();
        프로젝트.setColumns(2);
        프로젝트.setFocusable(false);
        프로젝트.setVisible(false);
        //버튼패널.add(프로젝트라벨);
        버튼패널.add(프로젝트);

        JLabel 일감라벨 = new JLabel("일감");
        일감라벨.setFont(font);
        일감 = new JTextField();
        일감.setColumns(3);
        일감.setFocusable(false);
        일감.setVisible(false);
        //버튼패널.add(일감라벨);
        버튼패널.add(일감);

        try {
            List<String> projectList = new ArrayList<>();
/*
            List<Entry<String, Integer>> list = new ArrayList<>(project.entrySet());
            list.sort(Entry.comparingByValue());
            list.forEach(System.out::println);
*/
            ReverseComparator comparator = new ReverseComparator(project);
            Map<String, Integer> result = new TreeMap<>(comparator);
            result.putAll(project);

            for(Entry entry : result.entrySet() ) {
                projectList.add( entry.getKey() + "(" + entry.getValue() + ")" );
            }

            String[] array = new String[projectList.size()];
            projectList.toArray(array);

            프로젝트선택박스 = new JComboBox(array);
            프로젝트선택박스.setSelectedIndex(0);
            프로젝트선택박스.setPreferredSize(new Dimension(200,25));
            프로젝트선택박스.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent event) {
                    JComboBox cb = (JComboBox) event.getSource();
                    String projectName = (String) cb.getSelectedItem();
                    String projectId = projectName.substring(projectName.lastIndexOf("(") + 1 , projectName.lastIndexOf(")"));
                    프로젝트.setText(projectId);
                    쿼리선택박스설정(projectId);
                    환경설정(projectId);
                    담당자옵션등록();
                    범주옵션등록();
                    중요도옵션등록();
                    업무유형옵션등록();
                    작업옵션등록();
                    상태옵션등록();
                }
            });
            JLabel p = new JLabel("프로젝트");
            p.setFont(font);
            //버튼패널.add(p);
            버튼패널.add(프로젝트선택박스);
        } catch (Exception e) {}

        String projectName = (String) 프로젝트선택박스.getSelectedItem();
        String projectId = projectName.substring(projectName.lastIndexOf("(") + 1 , projectName.lastIndexOf(")"));
        프로젝트.setText(projectId);


        try {
            쿼리선택박스 = new JComboBox();
            쿼리선택박스.setPreferredSize(new Dimension(180,25));
            쿼리선택박스설정(projectId);
            쿼리선택박스.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent event) {
                    JComboBox cb = (JComboBox) event.getSource();
                    String queryName = (String) cb.getSelectedItem();
                    String queryId = queryName.substring(queryName.lastIndexOf("(") + 1 , queryName.lastIndexOf(")"));
                    조회쿼리.setText(queryId);
                }
            });
            JLabel q = new JLabel("검색조건");
            q.setFont(font);
            //버튼패널.add(q);
            버튼패널.add(쿼리선택박스);

        } catch (Exception e) {}

        String queryName = (String) 쿼리선택박스.getSelectedItem();

        첨부파일버튼 = new JButton("첨부파일");
        첨부파일버튼.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                if (event.getActionCommand().equals("첨부파일")) {
                    버튼토글(false);
                    try {
                        if (event.getSource() == 첨부파일버튼) {
                            final JFileChooser fileChooser = new JFileChooser();
                            fileChooser.setMultiSelectionEnabled(true);
                            int returnVal = fileChooser.showOpenDialog(RedmineDialog.this);
                            if (returnVal == JFileChooser.APPROVE_OPTION) {
                                Collections.addAll(첨부파일, fileChooser.getSelectedFiles());
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        JOptionPane.showMessageDialog(null, e.getMessage(), "파일 첨부 오류", JOptionPane.WARNING_MESSAGE);
                    }
                    버튼토글(true);
                }
            }
        });
        GridBagConstraints 첨부파일버튼조건 = new GridBagConstraints();
        첨부파일버튼조건.insets = new Insets(0, -30, 5, 50);
        첨부파일버튼조건.fill = GridBagConstraints.EAST;
        첨부파일버튼조건.gridx = 1;
        버튼패널.add(첨부파일버튼);


        String queryId = StringUtils.isNullOrEmpty(queryName) ? "" : queryName.substring(queryName.lastIndexOf("(") + 1 , queryName.lastIndexOf(")"));
        조회쿼리.setText(queryId);

        Date date = new Date();

        JLabel 시작일시라벨 = new JLabel("시작");
        시작일시라벨.setFont(font);
        버튼패널.add(시작일시라벨);

        시작일시 = new UtilDateModel();
        Properties p1 = new Properties();
        p1.put("text.today", "Today");
        p1.put("text.month", "Month");
        p1.put("text.year", "Year");
        JDatePanelImpl 시작일시패널 = new JDatePanelImpl(시작일시, p1);
        JDatePickerImpl 시작일피커 = new JDatePickerImpl(시작일시패널, new DateLabelFormatter());
        시작일시.setDate(date.getYear() + 1900 , date.getMonth() , date.getDay());
        시작일시.setSelected(true);
        시작일피커.setTextEditable(true);
        시작일피커.setPreferredSize(new Dimension(170,25));
        버튼패널.add(시작일피커);

        JLabel 완료일시라벨 = new JLabel("완료");
        완료일시라벨.setFont(font);
        버튼패널.add(완료일시라벨);

        완료일시 = new UtilDateModel();
        Properties p2 = new Properties();
        p2.put("text.today", "Today");
        p2.put("text.month", "Month");
        p2.put("text.year", "Year");
        JDatePanelImpl 완료일시패널 = new JDatePanelImpl(완료일시, p2);
        JDatePickerImpl 완료일피커 = new JDatePickerImpl(완료일시패널, new DateLabelFormatter());
        완료일시.setDate(date.getYear() + 1900 , date.getMonth() , date.getDay());
        완료일시.setSelected(true);
        완료일피커.setTextEditable(true);
        완료일피커.setPreferredSize(new Dimension(170,25));
        버튼패널.add(완료일피커);

        등록버튼 = new JButton("등록/수정");
        등록버튼.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                if ( event.getActionCommand().equals("등록/수정")) {
                    try {
                        String 제목 = 제목필드.getText();
                        Integer 담당자 = 선택된담당자번호();
                        Integer 상태 = 선택된상태번호();
                        Date 작성일시 = 시작일시.isSelected() ? new Date(시작일시.getYear()-1900, 시작일시.getMonth(), 시작일시.getDay()) : new Date();
                        Date 종료일시 = 완료일시.isSelected() ? new Date(완료일시.getYear()-1900, 완료일시.getMonth(), 완료일시.getDay()) : null;
                        Integer 범주 = 선택된범주번호();
                        String 작업유형 = 선택된버튼조회(작업그룹);
                        String 내용 = 내용필드.getText();
                        Integer 연결일감 = 연결필드.getText().length() > 0 ? Integer.parseInt(연결필드.getText()) : null;
                        Integer 우선순위 = 선택된중요도번호();
                        Integer 프로젝트번호 = 프로젝트.getText().length() > 0 ? Integer.parseInt(프로젝트.getText()) : null;
                        Integer 일감번호 = 일감.getText().length() > 0 ? Integer.parseInt(일감.getText()) : null;

                        RedmineAction.modify( new Tracker().setId(선택된업무유형번호()).setName(선택된버튼조회(업무유형그룹))
                                ,일감번호,상태,우선순위,범주,작업유형,담당자,제목,내용,작성일시,종료일시,진척률변환(선택된버튼조회(상태그룹)),연결일감,프로젝트번호,null,첨부파일 , null);
                    } catch (Exception e) {
                        JOptionPane.showMessageDialog(null, "등록/수정에 실패하였습니다.", "오류", JOptionPane.WARNING_MESSAGE);
                    }
                }
            }
        });
        등록버튼.setActionCommand("등록/수정");
        버튼패널.add(등록버튼);

        선택등록버튼 = new JButton("선택 등록");
        선택등록버튼.setVisible(false);
        선택등록버튼.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                if ( event.getActionCommand().equals("선택 등록")) {
                    StringBuffer errorTitle = new StringBuffer();
                    버튼토글(false);
                    try {
                        int[] selectedIndices = searchedList.getSelectedIndices();
                        if ( selectedIndices.length > 0 ) {
                            for (Object text : searchedList.getSelectedValuesList()) {
                                String[] unit = text.toString().split("\\s　\\s");
                                String 제목 = unit[0];
                                Integer 담당자 = user.get(selectedProjectId).get(NotionUser.fromName(unit[1]).toString());
                                Integer 상태 = status.get(selectedProjectId).get("DONE");
                                String[] 시작일시 = unit[2] != null ? unit[2].replaceAll("\\s", "").split("년|월|일") : new String[0];
                                String[] 완료일시 = unit[3] != null ? unit[3].replaceAll("\\s", "").split("년|월|일") : new String[0];
                                Date 작성일시 = new Date();
                                Date 종료일시 = new Date();
                                if ( 시작일시.length > 2 ) {
                                    작성일시.setYear(Integer.parseInt(시작일시[0]) - 1900);
                                    작성일시.setMonth(Integer.parseInt(시작일시[1]) - 1);
                                    작성일시.setDate(Integer.parseInt(시작일시[2]));
                                }
                                if ( 완료일시.length > 2 ) {
                                    종료일시.setYear(Integer.parseInt(완료일시[0])-1900);
                                    종료일시.setMonth(Integer.parseInt(완료일시[1]) - 1);
                                    종료일시.setDate(Integer.parseInt(완료일시[2]));
                                }
                                Integer 범주 = category.get(selectedProjectId).get(unit[6]);
                                String 작업유형 = unit[7];
                                String 내용 = unit[4] != null ? unit[4] : "";
                                Integer 연결일감 = unit.length > 5 && !"".equals(unit[5])? Integer.parseInt(unit[5].replaceAll("#", "")) : null;
                                Integer 우선순위 = priority.get(selectedProjectId).get("1.필수");
                                Integer 일감번호 = 일감.getText() != null  && !"".equals(일감.getText()) ? Integer.parseInt(일감.getText()) : null;
                                Integer 프로젝트번호 = 프로젝트.getText() != null && !"".equals(프로젝트.getText()) ? Integer.parseInt(프로젝트.getText()) : null;

                                errorTitle.append(unit[0]);
                                RedmineAction.modify( new Tracker().setId( kinds.get(selectedProjectId).get("TASK") )
                                        ,일감번호,상태,우선순위,범주,작업유형,담당자,제목,내용,작성일시,종료일시,진척률변환("DONE"),연결일감,프로젝트번호 ,null , 첨부파일 , null);
                                errorTitle.setLength(0);
                            }
                        }
                    } catch (Exception e) {
                        JOptionPane.showMessageDialog(null,
                                "<html><body>" +
                                        "<p>선택된 데이터 등록 중 오류가 발생하였습니다.</p>" +
                                        "<p>오류 : '" + errorTitle + "'</p>" +
                                        "</body></html>"
                                , "오류", JOptionPane.WARNING_MESSAGE);
                    }
                    버튼토글(true);
                }
            }
        });
        선택등록버튼.setActionCommand("선택 등록");
        버튼패널.add(선택등록버튼);

        취소버튼 = new JButton("취      소");
        취소버튼.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                초기화();
            }
        });
        취소버튼.setActionCommand("취      소");
        버튼패널.add(취소버튼);


        종료버튼 = new JButton("종      료");
        종료버튼.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                System.exit(0);
            }
        });
        종료버튼.setActionCommand("종      료");
        버튼패널.add(종료버튼);
    }

    void 환경설정(String projectId){
        selectedProjectId = projectId;
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try{
            try{
                Class.forName("com.mysql.cj.jdbc.Driver");
                if(conn == null) {
                    Properties properties = new Properties();
                    properties.setProperty("user" , "redmine");
                    properties.setProperty("password" , "redmine0829" );
                    properties.setProperty("useSSL" , "true" );
                    properties.setProperty("characterEncoding" , "UTF-8" );
                    properties.setProperty("useUnicode" , "true" );
                    properties.setProperty("autoReconnection" , "true" );
                    properties.setProperty("failOverReadOnly" , "false" );
                    properties.setProperty("maxReconnects" , "10" );
                    conn = DriverManager.getConnection("jdbc:mysql://13.125.108.96:3306/redmine", properties );
                }
            } catch (ClassNotFoundException cnfe) {
                JOptionPane.showMessageDialog(null, "드라이버가 적합하지 않습니다.", "데이터베이스 오류", JOptionPane.WARNING_MESSAGE);
                System.exit(0);
            } catch (SQLException sqle) {
                JOptionPane.showMessageDialog(null, "데이터베이스에 연결하지 못했습니다", "통신오류", JOptionPane.WARNING_MESSAGE);
                System.exit(0);
            }

            // 카테고리
            pstmt = conn.prepareStatement("select id , name from issue_categories where project_id = ?");
            pstmt.setInt(1 , Integer.parseInt(selectedProjectId));
            rs = pstmt.executeQuery();
            Map map1 = new HashMap<String,Integer>();
            while(rs.next()){
                map1.put( rs.getString("name") , rs.getInt("id") );
            }
            category.put(selectedProjectId , map1);

            // 테스크
            pstmt = conn.prepareStatement("select replace(replace(replace(possible_values, '---', '') , '- ' , ',' ),char(10), '') as name from custom_fields where id = ?");
            pstmt.setInt(1 , Constants.ISSUE_PROJECT ? 10 : 9);
            rs = pstmt.executeQuery();
            Map map2 = new HashMap<String,Integer>();
            while(rs.next()){
                for ( String taskName : Arrays.asList(rs.getString("name").replaceFirst("\\,","").split(",")) ) {
                    map2.put( taskName , 0 );
                }
            }
            task.put(selectedProjectId , map2);
            // 상태
            pstmt = conn.prepareStatement(
                    "select id , name from ( " + ( Constants.ISSUE_PROJECT ? "select id , name , position from issue_statuses where id in ( 1,2,3,4,5,14,15 )" :
                            "select id , name , position from issue_statuses where id in (11,12,13) " ) + " ) t order by position asc");
            rs = pstmt.executeQuery();
            Map map3 = new HashMap<String,Integer>();
            while(rs.next()){
                map3.put( rs.getString("name") , rs.getInt("id") );
            }
            status.put(selectedProjectId , map3);

            // 트랙커
            pstmt = conn.prepareStatement("select * from projects_trackers a , trackers b where a.project_id = ? and a.tracker_id = b.id");
            pstmt.setInt(1 , Integer.parseInt(selectedProjectId));
            rs = pstmt.executeQuery();
            Map map4 = new HashMap<String,Integer>();
            while(rs.next()){
                map4.put( rs.getString("name") , rs.getInt("id") );
            }
            kinds.put(selectedProjectId , map4);

            // 중요도
            pstmt = conn.prepareStatement("select * from enumerations where type = ? order by position");
            pstmt.setString(1 , "IssuePriority");
            rs = pstmt.executeQuery();
            Map map5 = new HashMap<String,Integer>();
            while(rs.next()){
                map5.put( rs.getString("name") , rs.getInt("id") );
            }
            priority.put(selectedProjectId , map5);;

            // 사용자
            pstmt = conn.prepareStatement("select CONCAT(lastname ,firstname) as name , b.id from members a , users b where a.project_id = ? and a.user_id = b.id and login != '' and login != 'issue';");
            pstmt.setInt(1 , Integer.parseInt(selectedProjectId));
            rs = pstmt.executeQuery();
            Map map6 = new HashMap<String,Integer>();
            while(rs.next()){
                map6.put( rs.getString("name") , rs.getInt("id") );
            }
            if ( map6.keySet().size() <= 17 ) {
                map6.put( "사용자" , 0 );
            }
            user.put(selectedProjectId , map6);



        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try { pstmt.close(); conn.close(); } catch (Exception e) {}
        }
    }

    Connection 컨넥터설정(Connection conn){
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            if (conn == null) {
                Properties properties = new Properties();
                properties.setProperty("user", "redmine");
                properties.setProperty("password", "redmine0829");
                properties.setProperty("useSSL", "true");
                properties.setProperty("characterEncoding", "UTF-8");
                properties.setProperty("useUnicode", "true");
                properties.setProperty("autoReconnection", "true");
                properties.setProperty("failOverReadOnly", "false");
                properties.setProperty("maxReconnects", "10");
                return DriverManager.getConnection("jdbc:mysql://13.125.108.96:3306/redmine", properties);
            }
        } catch (ClassNotFoundException cnfe) {
            JOptionPane.showMessageDialog(null, "드라이버가 적합하지 않습니다.", "데이터베이스 오류", JOptionPane.WARNING_MESSAGE);
            System.exit(0);
        } catch (SQLException sqle) {
            JOptionPane.showMessageDialog(null, "데이터베이스에 연결하지 못했습니다", "통신오류", JOptionPane.WARNING_MESSAGE);
            System.exit(0);
        }
        return null;
    }

    void 프로젝트설정() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs1 = null;
        ResultSet rs2 = null;
        ResultSet rs3 = null;
        try {
            conn = 컨넥터설정(conn);

            // 프로젝트
            pstmt = conn.prepareStatement("select id , name , identifier from projects where id = ? or parent_id = ? order by id asc");
            pstmt.setInt(1, Integer.parseInt(Constants.PROJECT_ID)); //X1 최초 프로젝트
            pstmt.setInt(2, Integer.parseInt(Constants.PROJECT_ID)); //X1 최초 프로젝트
            rs1 = pstmt.executeQuery();

            List<Integer> projectNos = new ArrayList<>();
            while (rs1.next()) {
                pstmt = conn.prepareStatement( "select id , project_id from queries where project_id = ? and name = concat( ? , '전체 검색')" );
                pstmt.setInt(1, rs1.getInt("id"));
                pstmt.setString(2, "[검색] 일감");
                rs2 = pstmt.executeQuery();
                String projectKey = rs1.getString("name");
                if( rs2.next()){
                    projectKey = rs1.getString("name")+"["+rs2.getString("id")+"]";
                }
                project.put(projectKey, rs1.getInt("id"));
                projectNos.add(rs1.getInt("id"));
            }

            // 쿼리
            String query = "select project_id , id , name from queries where project_id in (";
            for ( int i = 0 ; i < projectNos.size() ; i++) {
                if ( i == 0 )  query += "?";
                else query += ",?";
            }
            query+= ") order by project_id";
            pstmt = conn.prepareStatement(query);
            int qidx = 0;
            for ( Integer no : projectNos ) {
                qidx++;
                pstmt.setInt(qidx, no);
            }

            rs3 = pstmt.executeQuery();

            Map<String,Integer> map = new HashMap<>();
            String currentProject =  "";
            int idx = 0;
            while (rs3.next()) {
                idx++;
                String projectNo = rs3.getString("project_id");
                if ( idx > 1 && !currentProject.equals(projectNo)) {
                    queries.put( currentProject , map);
                    map = new HashMap<>();
                }
                currentProject = projectNo;
                map.put(rs3.getString("name"), rs3.getInt("id"));
            }
            queries.put(currentProject,map);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                pstmt.close();
                conn.close();
            } catch (Exception e) {
            }
        }
    }

    void 버튼토글(boolean flag) {
        검색버튼.setEnabled(flag);
        파일검색버튼.setEnabled(flag);
        첨부파일버튼.setEnabled(flag);
        등록버튼.setEnabled(flag);
        선택등록버튼.setEnabled(flag);
        종료버튼.setEnabled(flag);
        취소버튼.setEnabled(flag);
    }

    void 초기화(){
        listModel.remove();
        searchedList.setModel(listModel);
        제목필드.setText("");
        내용필드.setText("");
        연결필드.setText("");
        상태그룹.clearSelection();
        중요도그룹.clearSelection();
        담당자그룹.clearSelection();
        업무유형그룹.clearSelection();
        작업그룹.clearSelection();
        범주그룹.clearSelection();
        일감.setText("");
        SimpleDateFormat simple = new SimpleDateFormat("yyyy년 MM월 dd일");
        시간설정(simple.format(new Date()),"시작일시");
        시간설정(simple.format(new Date()),"완료일시");
        String selectedProject = 프로젝트선택박스.getSelectedItem().toString();
        String projectId = selectedProject.substring(selectedProject.lastIndexOf("(") + 1 , selectedProject.lastIndexOf(")"));
        프로젝트.setText(projectId);
    }

    void 메인패널설정() {
        setBounds(500, 400, 1210, 754);
        getContentPane().setLayout(new BorderLayout(0,0));
        getContentPane().add(메인패널, BorderLayout.WEST);
        메인패널.setBorder(new EmptyBorder(5, 5, 5, 5));
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);
        setTitle(Constants.TITLE);
        GridBagLayout 메인패널레이아웃 = new GridBagLayout();
        메인패널레이아웃.columnWidths = new int[]{0, 0, 0, 0};
        메인패널레이아웃.rowHeights = new int[]{0, 0, 0, 0, 0};
        메인패널레이아웃.columnWeights = new double[]{0.0, 1.0, 0.0, Double.MIN_VALUE};
        메인패널레이아웃.rowWeights = new double[]{0.0, 0.0, 0.0, 1.0, Double.MIN_VALUE};
        메인패널.setLayout(메인패널레이아웃);
    }

    void 결과(double... args) {
        JLabel 결과라벨 = new JLabel("결       과");
        폰트설정(결과라벨, args);
        JPanel 결과패널 = new JPanel();
        GridBagConstraints 결과패널조건 = new GridBagConstraints();
        결과패널조건.gridwidth = 4;
        결과패널조건.gridheight = 1;
        결과패널조건.insets = new Insets(0, 0, 5, 0);
        결과패널조건.fill = GridBagConstraints.BOTH;
        결과패널조건.gridx = 1;
        결과패널조건.gridy = (int) args[0];
        결과패널조건.weighty = args[1];
        메인패널.add(결과패널, 결과패널조건);
        결과패널.setLayout(new BorderLayout(0, 0));
        //searchedListPane = new JScrollPane();
        searchedListPane = new JScrollPane(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS, JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS);
        searchedListPane.setPreferredSize(new Dimension(640, 200));
        결과패널.add(searchedListPane, BorderLayout.CENTER);
        searchedList = new JList();
        ListSelectionModel listSelectionModel = searchedList.getSelectionModel();
        listSelectionModel.addListSelectionListener(new EventListener());
        searchedListPane.setViewportView(searchedList);
    }

    void 검색(double... args) {
        JLabel 검색라벨 = new JLabel("검       색");
        폰트설정(검색라벨, args);
        검색필드 = new JTextField();
        GridBagConstraints 검색조건 = new GridBagConstraints();
        검색조건.insets = new Insets(0, 0, 5, 0);
        검색조건.gridwidth = 1;
        검색조건.fill = GridBagConstraints.BOTH;
        검색조건.gridx = 1;
        검색조건.gridy = (int) args[0];
        검색조건.weighty = args[1];
        메인패널.add(검색필드, 검색조건);

        조회쿼리 = new JTextField();
        조회쿼리.setVisible(false);
        조회쿼리.setText( 조건번호 );
        메인패널.add(조회쿼리);

        범위 = new JTextField();
        범위.setColumns(4);
        SimpleDateFormat simple = new SimpleDateFormat("M월W주");
        범위.setText( 보고주차 != null ? 보고주차 : simple.format(new Date()) );
        GridBagConstraints 범위조건 = new GridBagConstraints();
        범위조건.insets = new Insets(0, 15, 5, -20);
        범위조건.gridwidth = 1;
        범위조건.fill = GridBagConstraints.EAST;
        범위조건.gridx = 3;
        범위조건.gridy = (int) args[0];
        범위조건.weighty = args[1];
        메인패널.add(범위, 범위조건);

        검색버튼 = new JButton("검색");
        getRootPane().setDefaultButton(검색버튼);
        검색버튼.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                if (event.getActionCommand().equals("검색")) {
                    초기화();
                    선택등록버튼.setVisible(false);
                    등록버튼.setVisible(true);
                    java.util.List<Map<String,Object>> result = new ArrayList<>();
                    String value = 검색필드.getText();
                    if ( value != null && value.length() > 0) {
                        try {
                            if ( Pattern.compile("[0-9,]+").matcher(value).matches() ) {
                                result.clear();
                                if ( value.indexOf(",") > -1 ) {
                                    int index = 0;
                                    for ( String no : value.split("\\,")) {
                                        index++;
                                        Map<String, Object> map = new HashMap<>();
                                        try {
                                            Issue issue = RedmineAction.find(Integer.parseInt(no));
                                            if (issue != null) {
                                                추가(issue , map);
                                                result.add(map);
                                            }
                                            if ( index == 1 ) {
                                                선택(issue);  // 처음 row 선택
                                            }
                                        } catch (Exception e) {
                                            JOptionPane.showMessageDialog(null, "`" + no + "` 검색결과가 존재하지 않습니다.", "검색 결과", JOptionPane.WARNING_MESSAGE);
                                        }

                                    }
                                } else {
                                    try{
                                        Issue issue = RedmineAction.find(Integer.parseInt(value));
                                        if ( issue != null ) {
                                            선택(issue);
                                        }
                                    }catch (Exception e) {
                                        JOptionPane.showMessageDialog(null, "`" + value + "` 검색결과가 존재하지 않습니다.", "검색 결과", JOptionPane.WARNING_MESSAGE);
                                    }
                                }
                            } else {
                                java.util.List<Issue> issueList = RedmineAction.search(value , 프로젝트.getText() , Integer.parseInt(조회쿼리.getText()));
                                if ( issueList == null || issueList.size() == 0 ) {
                                    throw new RuntimeException();
                                }
                                for ( Issue issue : issueList ) {
                                    Map<String,Object> map = new HashMap<>();
                                    추가(issue , map);
                                    result.add(map);
                                }
                            }
                            if ( result.size() > 0 ) {
                                listModel.update(result);
                                searchedList.setModel(listModel);
                                searchedListPane.setViewportView(searchedList);
                            }
                        } catch (Exception e) {
                            JOptionPane.showMessageDialog(null, "`" + 검색필드.getText() + "` 검색결과가 존재하지 않습니다.", "검색 결과", JOptionPane.WARNING_MESSAGE);
                        }
                    } else {
                        JOptionPane.showMessageDialog(null, "검색값을 입력해주세요.", "입력값 오류", JOptionPane.WARNING_MESSAGE);
                    }
                    버튼토글(true);
                }
            }
        });
        GridBagConstraints 검색버튼조건 = new GridBagConstraints();
        검색버튼조건.insets = new Insets(0, -5, 5, 7);
        검색버튼조건.fill = GridBagConstraints.EAST;
        검색버튼조건.gridx = 2;
        검색버튼조건.gridy = (int) args[0];
        검색버튼조건.weighty = args[1];
        메인패널.add(검색버튼, 검색버튼조건);

        파일검색버튼 = new JButton("파일");
        파일검색버튼.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                if (event.getActionCommand().equals("파일")) {
                    초기화();
                    작업.setText("파일");
                    일감.setText("");
                    검색필드.setText("");
                    프로젝트.setText("");
                    버튼토글(false);
                    try {
                        java.util.List<Map<String,Object>> result = new ArrayList<>();
                        if (event.getSource() == 파일검색버튼) {
                            선택등록버튼.setVisible(true);
                            등록버튼.setVisible(false);
                            final JFileChooser fileChooser = new JFileChooser();
                            int returnVal = fileChooser.showOpenDialog(RedmineDialog.this);
                            if (returnVal == JFileChooser.APPROVE_OPTION) {
                                File file = fileChooser.getSelectedFile();
                                if ( file.exists() ) {
                                    result = 파일읽기(file);
                                    listModel.update(result);
                                    searchedList.setModel(listModel);
                                    searchedListPane.setViewportView(searchedList);
                                }
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        JOptionPane.showMessageDialog(null, e.getMessage(), "조회 오류", JOptionPane.WARNING_MESSAGE);
                    }
                    버튼토글(true);
                }
            }
        });
        GridBagConstraints 파일검색버튼조건 = new GridBagConstraints();
        파일검색버튼조건.insets = new Insets(0, -30, 5, 50);
        파일검색버튼조건.fill = GridBagConstraints.WEST;
        파일검색버튼조건.gridx = 3;
        파일검색버튼조건.gridy = (int) args[0];
        파일검색버튼조건.weighty = args[1];
        메인패널.add(파일검색버튼, 파일검색버튼조건);
    }

    void 내용(double... args) {
        JLabel 내용라벨 = new JLabel("내       용");
        폰트설정(내용라벨, args);
        내용필드 = new JTextArea(8,80);
        JPanel 내용패널 = new JPanel();
        GridBagConstraints 내용패널조건 = new GridBagConstraints();
        내용패널조건.gridwidth = 4;
        내용패널조건.insets = new Insets(0, 0, 5, 0);
        내용패널조건.fill = GridBagConstraints.BOTH;
        내용패널조건.gridx = 1;
        내용패널조건.gridy = (int) args[0];
        내용패널조건.weighty = args[1];
        메인패널.add(내용패널, 내용패널조건);
        내용패널.setLayout(new BorderLayout(0, 0));
        contentsPane = new JScrollPane(내용필드);
        내용패널.add(contentsPane, BorderLayout.CENTER);
    }

    void 폰트설정(JLabel 라벨, double[] args) {
        라벨.setFont(font);
        GridBagConstraints 라벨조건 = new GridBagConstraints();
        라벨조건.insets = new Insets(0, 0, 5, 5);
        라벨조건.gridx = 0;
        라벨조건.gridy = (int) args[0];
        메인패널.add(라벨, 라벨조건);
    }

    void 제목(double... args) {
        JLabel 제목라벨 = new JLabel("제       목");
        폰트설정(제목라벨, args);
        제목필드 = new JTextField();
        제목필드.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
            }
        });
        GridBagConstraints 제목조건 = new GridBagConstraints();
        제목조건.insets = new Insets(0, 0, 5, 9);
        제목조건.gridwidth = 2;
        제목조건.fill = GridBagConstraints.HORIZONTAL;
        제목조건.gridx = 1;
        제목조건.gridy = (int) args[0];
        제목조건.weighty = args[1];
        메인패널.add(제목필드, 제목조건);

        JLabel 연결라벨 = new JLabel("&");
        연결라벨.setFont(font);
        GridBagConstraints 연결라벨조건 = new GridBagConstraints();
        연결라벨조건.insets = new Insets(0, 105, 5, 0);
        연결라벨조건.gridx = 2;
        연결라벨조건.gridy = (int) args[0];
        메인패널.add(연결라벨, 연결라벨조건);

        연결필드 = new JTextField();
        GridBagConstraints 연결조건 = new GridBagConstraints();
        연결조건.insets = new Insets(0, 0, 5, 0);
        연결조건.gridwidth = 1;
        연결조건.fill = GridBagConstraints.HORIZONTAL;
        연결조건.gridx = 3;
        연결조건.gridy = (int) args[0];
        연결조건.weighty = args[1];
        메인패널.add(연결필드, 연결조건);
    }

    public void 상태(double... args) {
        JLabel 상태라벨 = new JLabel("상       태");
        폰트설정(상태라벨, args);
        상태패널 = new JPanel();
        //상태패널.setBorder(BorderFactory.createLineBorder(Color.gray));
        FlowLayout 상태패널레이아웃 = (FlowLayout) 상태패널.getLayout();
        상태패널레이아웃.setAlignment(FlowLayout.LEFT);
        GridBagConstraints 상태패널조건 = new GridBagConstraints();
        상태패널조건.gridwidth = 4;
        상태패널조건.insets = new Insets(0, 0, 5, 0);
        상태패널조건.fill = GridBagConstraints.BOTH;
        상태패널조건.gridx = 1;
        상태패널조건.gridy = (int) args[0];
        상태패널조건.weighty = args[1];
        메인패널.add(상태패널, 상태패널조건);
        상태옵션등록();
    }

    public void 상태옵션등록() {
        상태패널.removeAll();
        Enumeration<AbstractButton> e = 상태그룹.getElements();
        while ( e.hasMoreElements() ) {
            상태그룹.remove(e.nextElement());
        }
        상태패널.revalidate();
        상태패널.repaint();

        for (Entry entry : status.get(selectedProjectId).entrySet()) {
            JRadioButton radio = new JRadioButton(entry.getKey().toString());
            radio.setFont(font);
            상태패널.add(entry.getValue().toString(),radio);
            상태그룹.add(radio);
        }
    }

    public Integer 선택된상태번호(){
        String selected = 선택된버튼조회(상태그룹);
        if ( selected != null ) {
            for (Entry e : status.get(selectedProjectId).entrySet()) {
                if (selected.equals(e.getKey())) {
                    return (Integer) e.getValue();
                }
            }
        }
        return null;
    }

    public void 담당자(double... args) {
        JLabel 담당자라벨1 = new JLabel("담  당  자");
        담당자라벨1.setFont(font);
        GridBagConstraints 담당자조건1 = new GridBagConstraints();
        담당자조건1.insets = new Insets(0, 0, 2, 0);
        담당자조건1.gridx = 0;
        담당자조건1.gridy = (int) args[0];
        메인패널.add(담당자라벨1, 담당자조건1);
        담당자패널1 = new JPanel();
        //담당자패널1.setBorder(BorderFactory.createLineBorder(Color.gray));
        FlowLayout 담당자패널1레이아웃 = (FlowLayout) 담당자패널1.getLayout();
        담당자패널1레이아웃.setAlignment(FlowLayout.LEFT);
        GridBagConstraints 담당자패널1조건 = new GridBagConstraints();
        담당자패널1조건.gridwidth = 4;
        담당자패널1조건.insets = new Insets(0, 0, 5, 0);
        담당자패널1조건.fill = GridBagConstraints.BOTH;
        담당자패널1조건.gridx = 1;
        담당자패널1조건.gridy = (int) args[0];
        담당자패널1조건.weighty = args[1];
        메인패널.add(담당자패널1, 담당자패널1조건);

        JLabel 담당자라벨2 = new JLabel("");
        담당자라벨2.setFont(font);
        GridBagConstraints 담당자조건2 = new GridBagConstraints();
        담당자조건2.insets = new Insets(0, 0, 2, 0);
        담당자조건2.gridx = 0;
        담당자조건2.gridy = (int) args[0];
        메인패널.add(담당자라벨2, 담당자조건2);
        담당자패널2 = new JPanel();
        FlowLayout 담당자패널2레이아웃 = (FlowLayout) 담당자패널2.getLayout();
        담당자패널2레이아웃.setAlignment(FlowLayout.LEFT);
        GridBagConstraints 담당자패널2조건 = new GridBagConstraints();
        담당자패널2조건.gridwidth = 4;
        담당자패널2조건.insets = new Insets(0, 0, 5, 0);
        담당자패널2조건.fill = GridBagConstraints.BOTH;
        담당자패널2조건.gridx = 1;
        담당자패널2조건.gridy = (int) args[0]+1;
        담당자패널2조건.weighty = args[1];
        메인패널.add(담당자패널2, 담당자패널2조건);
        담당자옵션등록();
    }

    public void 담당자옵션등록() {
        담당자패널1.removeAll();
        담당자패널2.removeAll();
        Enumeration<AbstractButton> e = 담당자그룹.getElements();
        while ( e.hasMoreElements() ) {
            담당자그룹.remove(e.nextElement());
        }
        담당자패널1.revalidate();
        담당자패널2.revalidate();
        담당자패널1.repaint();
        담당자패널2.repaint();

        int index = 0;
        for (Entry entry : user.get(selectedProjectId).entrySet()) {
            index++;
            JRadioButton radio = new JRadioButton(entry.getKey().toString());
            radio.setFont(font);
            if ( "사용자".equals(entry.getKey().toString()) ) {
                radio.setEnabled(false);
                담당자패널2.add(entry.getValue().toString(),radio);
            } else if ( index <= 17) {
                담당자패널1.add(entry.getValue().toString(),radio);
            } else {
                담당자패널2.add(entry.getValue().toString(),radio);
            }

            담당자그룹.add(radio);
        }
    }

    public Integer 선택된담당자번호(){
        String selected = 선택된버튼조회(담당자그룹);
        if ( selected != null ) {
            for (Entry e : user.get(selectedProjectId).entrySet()) {
                if (selected.equals(e.getKey())) {
                    return (Integer) e.getValue();
                }
            }
        }
        return null;
    }


    public void 작업(double... args) {
        JLabel 작업라벨 = new JLabel("작업 유형");
        작업라벨.setFont(font);
        GridBagConstraints 작업조건 = new GridBagConstraints();
        작업조건.insets = new Insets(0, 0, 2, 0);
        작업조건.gridx = 0;
        작업조건.gridy = (int) args[0];
        메인패널.add(작업라벨, 작업조건);
        작업패널 = new JPanel();
        //작업패널.setBorder(BorderFactory.createLineBorder(Color.gray));
        FlowLayout 작업패널레이아웃 = (FlowLayout) 작업패널.getLayout();
        작업패널레이아웃.setAlignment(FlowLayout.LEFT);
        GridBagConstraints 작업패널조건 = new GridBagConstraints();
        작업패널조건.gridwidth = 4;
        작업패널조건.insets = new Insets(0, 0, 5, 0);
        작업패널조건.fill = GridBagConstraints.BOTH;
        작업패널조건.gridx = 1;
        작업패널조건.gridy = (int) args[0];
        작업패널조건.weighty = args[1];
        메인패널.add(작업패널, 작업패널조건);
        작업옵션등록();
    }

    public void 작업옵션등록() {
        작업패널.removeAll();
        Enumeration<AbstractButton> e = 작업그룹.getElements();
        while ( e.hasMoreElements() ) {
            작업그룹.remove(e.nextElement());
        }
        작업패널.revalidate();
        작업패널.repaint();

        for (Entry entry : task.get(selectedProjectId).entrySet()) {
            JRadioButton radio = new JRadioButton(entry.getKey().toString());
            radio.setFont(font);
            if ("개발".equals(entry.getKey())) radio.setSelected(true);
            작업패널.add(entry.getValue().toString(),radio);
            작업그룹.add(radio);
        }
    }

    public Integer 선택된작업번호(){
        String selected = 선택된버튼조회(작업그룹);
        if ( selected != null ) {
            for (Entry e : task.get(selectedProjectId).entrySet()) {
                if (selected.equals(e.getKey())) {
                    return (Integer) e.getValue();
                }
            }
        }
        return null;
    }

    public void 범주(double... args) {
        JLabel 범주라벨 = new JLabel("범       주");
        범주라벨.setFont(font);
        GridBagConstraints 범주조건 = new GridBagConstraints();
        범주조건.insets = new Insets(0, 0, 2, 5);
        범주조건.gridx = 0;
        범주조건.gridy = (int) args[0];
        메인패널.add(범주라벨, 범주조건);
        범주패널 = new JPanel();
        //범주패널.setBorder(BorderFactory.createLineBorder(Color.gray));
        FlowLayout 범주패널레이아웃 = (FlowLayout) 범주패널.getLayout();
        범주패널레이아웃.setAlignment(FlowLayout.LEFT);
        GridBagConstraints 범주패널조건 = new GridBagConstraints();
        범주패널조건.gridwidth = 4;
        범주패널조건.insets = new Insets(0, 0, 2, 0);
        범주패널조건.fill = GridBagConstraints.BOTH;
        범주패널조건.gridx = 1;
        범주패널조건.gridy = (int) args[0];
        범주패널조건.weighty = args[1];
        메인패널.add(범주패널, 범주패널조건);
        범주옵션등록();
    }

    public void 범주옵션등록() {
        범주패널.removeAll();
        Enumeration<AbstractButton> e = 범주그룹.getElements();
        while ( e.hasMoreElements() ) {
            범주그룹.remove(e.nextElement());
        }
        범주패널.revalidate();
        범주패널.repaint();
        for (Entry entry : category.get(selectedProjectId).entrySet()) {
            JRadioButton radio = new JRadioButton(entry.getKey().toString());
            radio.setFont(font);
            범주패널.add(entry.getValue().toString(),radio);
            범주그룹.add(radio);
        }
    }

    public Integer 선택된범주번호(){
        String selected = 선택된버튼조회(범주그룹);
        if ( selected != null ) {
            for (Entry e : category.get(selectedProjectId).entrySet()) {
                if (selected.equals(e.getKey())) {
                    return (Integer) e.getValue();
                }
            }
        }
        return null;
    }

    public void 업무유형(double... args) {
        JLabel 업무유형라벨 = new JLabel("업무 유형");
        업무유형라벨.setFont(font);
        GridBagConstraints 업무유형조건 = new GridBagConstraints();
        업무유형조건.insets = new Insets(0, 0, 2, 5);
        업무유형조건.gridx = 0;
        업무유형조건.gridy = (int) args[0];
        메인패널.add(업무유형라벨, 업무유형조건);
        업무유형패널 = new JPanel();
        //업무유형패널.setBorder(BorderFactory.createLineBorder(Color.gray));
        FlowLayout 업무유형패널레이아웃 = (FlowLayout) 업무유형패널.getLayout();
        업무유형패널레이아웃.setAlignment(FlowLayout.LEFT);
        GridBagConstraints 업무유형패널조건 = new GridBagConstraints();
        업무유형패널조건.gridwidth = 4;
        업무유형패널조건.insets = new Insets(0, 0, 2, 0);
        업무유형패널조건.fill = GridBagConstraints.BOTH;
        업무유형패널조건.gridx = 1;
        업무유형패널조건.gridy = (int) args[0];
        업무유형패널조건.weighty = args[1];
        메인패널.add(업무유형패널, 업무유형패널조건);
        업무유형옵션등록();
    }

    public void 업무유형옵션등록() {
        업무유형패널.removeAll();
        Enumeration<AbstractButton> e = 업무유형그룹.getElements();
        while ( e.hasMoreElements() ) {
            업무유형그룹.remove(e.nextElement());
        }
        업무유형패널.revalidate();
        업무유형패널.repaint();

        for (Entry entry : kinds.get(selectedProjectId).entrySet()) {
            JRadioButton radio = new JRadioButton(entry.getKey().toString());
            radio.setFont(font);
            업무유형패널.add(entry.getValue().toString(),radio);
            업무유형그룹.add(radio);
        }
    }

    public Integer 선택된업무유형번호(){
        String selected = 선택된버튼조회(업무유형그룹);
        if ( selected != null ) {
            for (Entry e : kinds.get(selectedProjectId).entrySet()) {
                if (selected.equals(e.getKey())) {
                    return (Integer) e.getValue();
                }
            }
        }
        return null;
    }

    public void 중요도(double... args) {
        JLabel 중요도라벨 = new JLabel("중  요  도");
        폰트설정(중요도라벨, args);
        중요도패널 = new JPanel();
        //중요도패널.setBorder(BorderFactory.createLineBorder(Color.gray));
        FlowLayout 중요도패널레이아웃 = (FlowLayout) 중요도패널.getLayout();
        중요도패널레이아웃.setAlignment(FlowLayout.LEFT);
        GridBagConstraints 중요도패널조건 = new GridBagConstraints();
        중요도패널조건.gridwidth = 4;
        중요도패널조건.insets = new Insets(0, 0, 5, 0);
        중요도패널조건.fill = GridBagConstraints.BOTH;
        중요도패널조건.gridx = 1;
        중요도패널조건.gridy = (int) args[0];
        중요도패널조건.weighty = args[1];
        메인패널.add(중요도패널, 중요도패널조건);
        중요도옵션등록();
    }

    public void 중요도옵션등록() {
        중요도패널.removeAll();
        Enumeration<AbstractButton> e = 중요도그룹.getElements();
        while ( e.hasMoreElements() ) {
            중요도그룹.remove(e.nextElement());
        }
        중요도패널.revalidate();
        중요도패널.repaint();
        for (Entry entry : priority.get(selectedProjectId).entrySet()) {
            JRadioButton radio = new JRadioButton(entry.getKey().toString());
            radio.setFont(font);
            중요도패널.add(entry.getValue().toString(),radio);
            중요도그룹.add(radio);
        }
    }

    public Integer 선택된중요도번호(){
        String selected = 선택된버튼조회(중요도그룹);
        if ( selected != null ) {
            for (Entry e : priority.get(selectedProjectId).entrySet()) {
                if (selected.equals(e.getKey())) {
                    return (Integer) e.getValue();
                }
            }
        }
        return null;
    }

    public String 선택된버튼조회 ( ButtonGroup buttonGroup ) {
        Enumeration<AbstractButton> buttons = buttonGroup.getElements();
        while (buttons.hasMoreElements()) {
            AbstractButton button = buttons.nextElement();
            if (button.isSelected()) {
                return button.getText();
            }
        }
        return null;
    }

    public static void 버튼선택(ButtonGroup buttonGroup , String text) {
        for (Enumeration<AbstractButton> buttons = buttonGroup.getElements(); buttons.hasMoreElements();) {
            AbstractButton button = buttons.nextElement();
            if (button.getText().equals(text) || button.getText().contains(text)) {
                button.setSelected(true);
            }
        }
    }

    public static Integer 진척률변환(String status){
        switch (status) {
            case "IN-PROGRESS": return 50;
            case "DONE": return 100;
            default : return 0;
        }
    }

    static void 선택적용(){
        if ( searchedList.getSelectedValuesList() != null && searchedList.getSelectedValuesList().size() > 0) {
            String[] unit = searchedList.getSelectedValuesList().get(0).toString().split("\\s　\\s");
            제목필드.setText(unit[0]);
            String name = NotionUser.fromName(unit[1].replaceAll("\"","")) != null ?
                    NotionUser.fromName(unit[1].replaceAll("\"","")).toString() :
                    unit[1].replaceAll("\"","");
            버튼선택(담당자그룹, name);
            시간설정(unit[2].replaceAll("\\s", "") , "시작일시");
            시간설정(unit[3].replaceAll("\\s", "") , "완료일시");
            내용필드.setText(unit[4]);
            try { 연결필드.setText(unit[5]); } catch (Exception e) {}
            try { 버튼선택(범주그룹, unit[6]); } catch (Exception e) { 범주그룹.clearSelection(); }
            if (unit.length > 7 && unit[7] != null && !"".equals(unit[7])) {
                버튼선택(작업그룹, unit[7]);
            } else {
                작업그룹.clearSelection();
            }
            if (unit.length > 8 && unit[8] != null && !"".equals(unit[8])) {
                버튼선택(업무유형그룹, unit[8]);
            } else {
                버튼선택(업무유형그룹, "TASK");
            }
            if (unit.length > 9 && unit[9] != null && !"".equals(unit[9])) {
                프로젝트.setText(unit[9]);
            }
            if (unit.length > 10 && unit[10] != null  && !"".equals(unit[10])) {
                일감.setText(unit[10]);
            }
            if (unit.length > 11 && unit[11] != null && !"".equals(unit[11])) {
                버튼선택(상태그룹, "파일".equals(작업.getText()) ? "DONE" : unit[11]);
            }
            if (unit.length > 12 && unit[12] != null && !"".equals(unit[12]) ) {
                버튼선택(중요도그룹, unit[12]);
            } else {
                버튼선택(중요도그룹, "1.필수");
            }
        }
    }

    static void 시간설정( String 시간문자열 , String 타겟) {
        String[] 시간배열 = 시간문자열 != null ? 시간문자열.replaceAll("\\s", "").split("년|월|일") : new String[0];
        if ( 시간배열.length > 2 ) {
            if ( 타겟.equals("시작일시") ) {
                시작일시.setDate(Integer.parseInt(시간배열[0]),Integer.parseInt(시간배열[1]) - 1,Integer.parseInt(시간배열[2]));
            }
            if ( 타겟.equals("완료일시") ) {
                완료일시.setDate(Integer.parseInt(시간배열[0]),Integer.parseInt(시간배열[1]) - 1,Integer.parseInt(시간배열[2]));
            }
        }
    }

    static List<Map<String,Object>> 파일읽기(File resource){
        BufferedReader br = null;
        BufferedReader childBr = null;
        String line;
        List<Map<String,Object>> result = new ArrayList<>();
        try {
            br = new BufferedReader(new java.io.FileReader(resource));
            File childPath = new File(resource.getParent() + "/" + resource.getName().substring(0 , resource.getName().lastIndexOf(".") ));
            File[] files = null;
            if (childPath.exists()) {
                files = childPath.listFiles();
            }
            List<String> headers = new ArrayList<>();
            int rows = 0;
            int lineCnt = 0;
            while((line = br.readLine()) != null) {
                lineCnt++;
                StringBuffer subject = new StringBuffer();
                if (line.startsWith("\"")) { // 제목에 따옴표가 있는 경우
                    int q1 = line.indexOf("\"")+1;
                    int q2 = line.lastIndexOf("\"");
                    subject.append(line.substring(q1,q2));
                    line = subject.toString().replaceAll("\\,|\\|","，" ).replaceFirst("^[\\s]","") + line.substring(q2 + 1);
                }
                if ( line.length() > 6 ) { // 최소한 콤마갯수 이상 문자열
                    String[] texts = line.split(",");
                    rows++;
                    Map<String,Object> map = new HashMap<>();
                    for(int i = 0; i < texts.length; i++) {
                        if ( rows == 1 ) {
                            headers.add(texts[i]);//첫줄은 헤더
                        } else {
                            if ( texts[0] != null && !texts[0].equals("New Task") && !"".equals(texts[0]) ){ // 제목이 존재하는경우
                                String key = headers.get(i).replaceAll("\\s|\\t","");

                                if (i == 0) {
                                    Pattern pattern = Pattern.compile("(#[0-9]+)(.+)");
                                    Matcher matcher = pattern.matcher(texts[i]);
                                    String sbj = "";
                                    boolean flag = matcher.find();
                                    if ( flag ) {
                                        if ( matcher.group(2).startsWith(" ") ) {
                                            sbj = matcher.group(2).replaceFirst(" " , "");
                                        }
                                    }

                                    map.put( key , flag  ? sbj : texts[i]);
                                    map.put("연결일감" ,  flag ? matcher.group(1).replaceAll("\\#|\\s" , "") : "");
                                } else {
                                    map.put( key, texts[i]);
                                }

                                if ( i == 0 ) { // 이름일경우 연관된 일감과 내용을 파일에서 검색함
                                    if ( files != null ) {
                                        for ( File file : files ) {
                                            if ( file.isFile() ) {
                                                // 내용 제목과 같은 파일을 읽어 처리함
                                                String subjectFileName = texts[0].replaceAll("，",",").replaceAll("\"","");

                                                // 마지막자가 누락되는 경우가 있음
                                                String 내용 = "";
                                                String 파일명 = file.getName().substring(0 , file.getName().lastIndexOf(" "));
                                                if ( 파일명.charAt(파일명.length() -1) > 122) {
                                                    파일명 = 파일명.substring(0, 파일명.length() - 1);
                                                }
                                                if (subjectFileName.replaceAll("(/|\\s/\\s|\\s/|/\\s)" , " ").contains(파일명) && file.getName().endsWith(".md")) {
                                                    String childLine;
                                                    StringBuffer contents = new StringBuffer();
                                                    childBr = new BufferedReader(new java.io.FileReader(file));
                                                    while( (childLine = childBr.readLine()) != null ) {
                                                        if ( !( childLine.startsWith("담당자") || childLine.startsWith("상태") || childLine.startsWith("완료일시") || childLine.startsWith("작성일시") || childLine.startsWith("범주")) ) {
                                                            contents.append("<p>").append(childLine.replaceAll("#","").replaceFirst(" ","")).append("</p>").append("\n");
                                                        }
                                                    }
                                                    map.put("내용" , contents.toString());
                                                    contents.setLength(0);
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    String[] exclude = { "할 일" , "진행 중" , "완료" , "이슈"};

                    if (lineCnt > 1 && line.length() > 0) {
                        boolean flag = false;
                        String range = 범위.getText();
                        for ( Map.Entry entry : map.entrySet()) {
                            if ( entry.getKey().equals("상태") ) {
                                if (  range != null && range.length() > 0 ) {
                                    if ( range.equals(entry.getValue()) ) {
                                        flag = true;
                                        break;
                                    }
                                } else {
                                    if ( !Arrays.asList(exclude).contains(entry.getValue()) ) {
                                        flag = true;
                                        break;
                                    }
                                }
                            }
                        }
                        if (flag) {
                            AtomicBoolean existCont = new AtomicBoolean(false);
                            map.keySet().forEach(k -> {
                                if (k.equals("내용")) existCont.set(true);
                            });
                            if (!existCont.get()) map.put("내용", "");
                            result.add(map);
                        }
                    }
                }
            }
            return result;
        } catch (Exception e) {
            throw new RuntimeException("파일의 규격을 확인해주세요");
        }
    }

    void 선택(Issue issue){
        버튼선택(상태그룹, issue.getStatusName());
        버튼선택(중요도그룹, issue.getPriorityText());
        버튼선택(업무유형그룹, issue.getTracker().getName());
        try {
            버튼선택(범주그룹, issue.getCategory().getName());
        } catch (Exception e) {
            범주그룹.clearSelection();
        }
        버튼선택(담당자그룹, issue.getAssigneeName());
        버튼선택(작업그룹, issue.getCustomFieldById(9).getValue());
        제목필드.setText(issue.getSubject());
        내용필드.setText(issue.getDescription());
        try { 연결필드.setText(issue.getParentId().toString()); } catch (Exception e) {}
        SimpleDateFormat simple = new SimpleDateFormat("yyyy년 MM월 dd일");
        try { 시간설정(simple.format(issue.getStartDate()),"시작일시"); } catch (Exception e) {}
        try { 시간설정(simple.format(issue.getDueDate()),"완료일시");  } catch (Exception e) {}
        프로젝트.setText(issue.getProjectId().toString());
        일감.setText(issue.getId().toString());
    }

    void 추가(Issue issue , Map map){
        SimpleDateFormat simple = new SimpleDateFormat("yyyy년 MM월 dd일");
        map.put("이름", issue.getSubject());
        map.put("담당자", issue.getAssigneeName());
        map.put("상태", issue.getStatusName());
        map.put("작성일시", issue.getStartDate() != null ? simple.format(issue.getStartDate()) : null);
        map.put("완료일시", issue.getDueDate() != null ? simple.format(issue.getDueDate()) : null);
        map.put("범주", issue.getCategory() != null ? issue.getCategory().getName() : null);
        map.put("작업유형", issue.getCustomFieldById(9) != null ? issue.getCustomFieldById(9).getValue() : null);
        map.put("내용", issue.getDescription());
        map.put("연결일감", issue.getParentId());
        map.put("업무유형", issue.getTracker().getName());
        map.put("프로젝트번호", issue.getProjectId());
        map.put("일감번호", issue.getId());
        map.put("중요도", issue.getPriorityText().substring(issue.getPriorityText().indexOf(".") + 1));
    }

    void 쿼리선택박스설정(String projectId){
        try {
            DefaultComboBoxModel model = new DefaultComboBoxModel();
            쿼리선택박스.setModel(model);

            for ( Entry entry : queries.get(projectId).entrySet() ){
                쿼리선택박스.addItem(entry.getKey() +"("+ entry.getValue() + ")");
            }
        } catch (Exception e) {

        }
    }


    static class ReverseComparator implements Comparator<Object> {
        Map<String, Integer> map;
        public ReverseComparator(Map<String, Integer> map) {
            this.map = map;
        }
        public int compare(Object o1, Object o2) {
            if (map.get(o2) == map.get(o1)) return 1;
            else return (map.get(o1)).compareTo(map.get(o2));
        }
    }
}
