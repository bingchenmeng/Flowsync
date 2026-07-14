package com.flowsync.backend.service;

import com.flowsync.backend.entity.TaskLog;
import com.flowsync.backend.mapper.TaskLogMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 文件功能：组织进度记录查询和新增业务。
 * 文件联系：TaskLogController 调用本 Service；本 Service 校验 0-100 进度和说明文字；
 * TaskLogMapper 写入 task_log；项目查询通过最新日志计算项目进度。
 */
@Service
public class TaskLogService {
    private final TaskLogMapper taskLogMapper;
    public TaskLogService(TaskLogMapper taskLogMapper) { this.taskLogMapper = taskLogMapper; }

    public List<TaskLog> list(Long taskId) { return taskLogMapper.findAll(taskId); }

    public TaskLog create(TaskLog log) {
        if (log == null || log.getTaskId() == null) throw new IllegalArgumentException("关联任务不能为空");
        if (log.getProgressPercent() == null || log.getProgressPercent() < 0 || log.getProgressPercent() > 100) throw new IllegalArgumentException("进度必须在0到100之间");
        if (!StringUtils.hasText(log.getContent())) throw new IllegalArgumentException("进度说明不能为空");
        taskLogMapper.insert(log);
        return log;
    }
}
