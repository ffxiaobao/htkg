package com.htkg.htkgbackend.scheduledTasks;


import com.htkg.htkgbackend.service.ITest1CalculateService;
import com.htkg.htkgbackend.util.HttpRequestUtil;
import lombok.AllArgsConstructor;
import net.sf.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * @author hx
 */
@Component
@EnableScheduling
public class AssessmentInstrumentTasks {

    @Autowired
    private DataSource dataSource;
    @Autowired
    ITest1CalculateService test1CalculateService;
    @Value("${task.time}")
    private long taskTime;
    @Value("${task.noticeUrl}")
    private String noticeUrl;

//    @Scheduled(fixedRateString = "#{@AssessmentInstrumentTasks.taskTime}")
    @Scheduled(fixedRateString = "${task.time}")
    public void checkTaskStatus() {
        System.out.println("*******************************开始检查任务状态*******************************");
        List<TaskStatus> tasks = queryPendingAndFailedTasks();
        for (TaskStatus task : tasks) {
            JSONObject noticeBody = new JSONObject();
            noticeBody.put("taskID", task.taskId);
            noticeBody.put("status", task.status);
            noticeBody.put("msgContent", task.msgContent);
            String jsonBody = noticeBody.toString();
            try {
                HttpRequestUtil.sendPostRequest(noticeUrl, jsonBody);
            } catch (Exception e) {
                System.err.println("通知接口调用失败: " + e.getMessage());
            }
        }
        System.out.println("*******************************任务执行完成*******************************");
    }

    private List<TaskStatus> queryPendingAndFailedTasks() {
        List<TaskStatus> tasks = new ArrayList<>();
        String sql = "SELECT task_id, status, msg_content FROM DZ.task_record WHERE status IN (-1, 0)";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                TaskStatus task = new TaskStatus();
                task.taskId = rs.getInt("task_id");
                task.status = rs.getInt("status");
                task.msgContent = rs.getString("msg_content");
                tasks.add(task);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return tasks;
    }

    private static class TaskStatus {
        int taskId;
        int status;
        String msgContent;
    }

//    @Async
//    @Scheduled(fixedDelay = 10000)  //间隔10秒
//    public void userTakeDrug() throws InterruptedException {
//        System.out.println("111");
//    }
}
