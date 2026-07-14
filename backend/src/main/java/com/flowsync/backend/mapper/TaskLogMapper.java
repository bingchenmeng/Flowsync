package com.flowsync.backend.mapper;

import com.flowsync.backend.entity.TaskLog;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 文件功能：读写 task_log 进度记录表。
 * 文件联系：TaskLogService 调用本 Mapper；TaskLogController 暴露 /api/task-logs；
 * 查询关联 task_info 和 sys_user，Progress.vue 展示可读任务名、操作人和进度说明。
 */
@Mapper
public interface TaskLogMapper {
    /** 查询进度时间线，可按任务筛选。 */
    @Select("""
        SELECT l.id, l.task_id AS taskId, t.title AS taskTitle,
               l.progress_percent AS progressPercent, l.content,
               l.operator_id AS operatorId, u.real_name AS operatorName,
               l.create_time AS createTime
        FROM task_log l
        INNER JOIN task_info t ON t.id = l.task_id
        LEFT JOIN sys_user u ON u.id = l.operator_id
        WHERE (#{taskId} IS NULL OR l.task_id = #{taskId})
        ORDER BY l.create_time DESC, l.id DESC
        """)
    List<TaskLog> findAll(Long taskId);

    /** 新增任务进度记录，由数据库生成编号和时间。 */
    @Insert("INSERT INTO task_log (task_id, progress_percent, content, operator_id) VALUES (#{taskId}, #{progressPercent}, #{content}, #{operatorId})")
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    int insert(TaskLog log);
}
