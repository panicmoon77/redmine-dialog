package com.application;

import org.quartz.*;
import org.quartz.impl.StdSchedulerFactory;

import javax.swing.*;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.net.HttpURLConnection;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.Set;

public class RedmineApplication {

    public static void main(String[] args) {
        System.setProperty("file.encoding","UTF-8");
        System.setProperty("console.encoding","UTF-8");

        try {
            if ( Constants.BATCH || ( args.length > 0 && args[0].equalsIgnoreCase("batch"))) {
                // PATCH 활성화
                allowMethods("PATCH");

                System.out.println( "## 배치 모드로 구동되었습니다." );
                System.out.println( "## CRON_SCHEDULE : " + Constants.CRON_SCHEDULE );

                // 주기적으로 완료 일감을 레드마인에 등록함
                JobDetail job = JobBuilder.newJob(NotionScheduleAction.class).withIdentity("notionJob", "syncronizeTasks").build();

                Trigger trigger = TriggerBuilder.newTrigger()
                        .withIdentity("notionCronTrigger", "syncronizeTasks")
                        .withSchedule(CronScheduleBuilder.cronSchedule(Constants.CRON_SCHEDULE))
                        .build();

                Scheduler scheduler = new StdSchedulerFactory().getScheduler();
                scheduler.start();
                scheduler.scheduleJob(job, trigger);

                while( true ) {
                    if ( new Date().getSeconds() % 10 == 0 ) {
                        SimpleDateFormat df = new SimpleDateFormat("mm분ss초");
                        System.out.println(df.format(new Date()) );
                        Thread.sleep(9999);
                    }
                }
            } else {

                // Dialog 를 표출하여 수동으로 레드마인 등록을 수행함
                RedmineDialog redmineDialog;

                String searchKey = args.length > 1 ? args[1] : null;
                String week = args.length > 0 ? args[0] : null;
                redmineDialog = new RedmineDialog(week, searchKey);
                redmineDialog.setModal(true);
                redmineDialog.setVisible(true);
                redmineDialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

                int[] selectedIndices = redmineDialog.searchedList.getSelectedIndices();
                if (selectedIndices == null) {
                    System.out.println("No data selected.");
                    return;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            System.exit(0);
        }
    }

    private static void allowMethods(String... methods) {
        try {
            Field methodsField = HttpURLConnection.class.getDeclaredField("methods");

            Field modifiersField = Field.class.getDeclaredField("modifiers");
            modifiersField.setAccessible(true);
            modifiersField.setInt(methodsField, methodsField.getModifiers() & ~Modifier.FINAL);

            methodsField.setAccessible(true);

            String[] oldMethods = (String[]) methodsField.get(null);
            Set<String> methodsSet = new LinkedHashSet<>(Arrays.asList(oldMethods));
            methodsSet.addAll(Arrays.asList(methods));
            String[] newMethods = methodsSet.toArray(new String[0]);

            methodsField.set(null/*static field*/, newMethods);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }
}
