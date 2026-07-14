package com.flowsync.backend.entity;

import java.time.LocalDateTime;

/**
 * 文件功能：承载任务进度跟踪记录。
 * 文件联系：TaskLogMapper 读写 task_log；TaskLogService 校验进度范围；
 * TaskLogController 提供进度接口；Progress.vue 展示记录并通过新增表单写入数据库。
 */
public class TaskLog {
    private Long id;
    private Long taskId;
    private String taskTitle;
    private Integer progressPercent;
    private String content;
    private Long operatorId;
    private String operatorName;
    private LocalDateTime createTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getTaskId() { return taskId; }
    public void setTaskId(Long taskId) { this.taskId = taskId; }
    public String getTaskTitle() { return taskTitle; }
    public void setTaskTitle(String taskTitle) { this.taskTitle = taskTitle; }
    public Integer getProgressPercent() { return progressPercent; }
    public void setProgressPercent(Integer progressPercent) { this.progressPercent = progressPercent; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public Long getOperatorId() { return operatorId; }
    public void setOperatorId(Long operatorId) { this.operatorId = operatorId; }
    public String getOperatorName() { return operatorName; }
    public void setOperatorName(String operatorName) { this.operatorName = operatorName; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}
