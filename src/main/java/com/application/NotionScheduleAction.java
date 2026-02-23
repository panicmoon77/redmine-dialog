package com.application;

import org.quartz.Job;
import org.quartz.JobExecutionContext;

public class NotionScheduleAction implements Job {

    @Override
    public void execute(JobExecutionContext context) {
        // 진행중 테스크에서 완료일자가 초과된 항목은 지연 상태로 변경한다
        if ( !Constants.ISSUE_PROJECT ) {
            NotionDelayAction.changeTaskGroup();
        }
        // 완료 테스크 레드마인 등록 이후 주단위 별도 그룹으로 이동처리
        NotionCompleteAction.registRemineTask();

    }
}
