package com.flowsync.backend.mapper;

import com.flowsync.backend.entity.Task;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 文件功能：负责任务模块与 task_info 数据表之间的数据访问。
 *
 * 业务联系：
 * - TaskService 调用本接口，不直接把 SQL 暴露给 Controller；
 * - 查询时关联项目和用户表，返回页面需要的可读名称；
 * - 新增、状态修改、删除最终都会落到 task_info；
 * - TaskController 将这些业务能力暴露为 REST 接口。
 *
 * 业务边界：
 * - 本文件只负责数据库读写；
 * - 状态合法性、标题非空等业务校验放在 Service；
 * - 删除任务会受数据库外键约束保护，已有日志的任务可能无法直接删除。
 */
@Mapper
public interface TaskMapper {

    /** 查询任务列表，并补充所属项目、负责人和创建人名称。 */
    @Select("""
            SELECT
                t.id,
                t.project_id AS projectId,
                t.parent_id AS parentId,
                t.title,
                t.description,
                t.assignee_id AS assigneeId,
                assignee.real_name AS assigneeName,
                t.creator_id AS creatorId,
                creator.real_name AS creatorName,
                p.name AS projectName,
                t.status,
                t.priority,
                t.due_date AS dueDate,
                t.ai_suggestion AS aiSuggestion,
                t.create_time AS createTime
            FROM task_info t
            INNER JOIN project_info p ON p.id = t.project_id
            LEFT JOIN sys_user assignee ON assignee.id = t.assignee_id
            LEFT JOIN sys_user creator ON creator.id = t.creator_id
            ORDER BY t.create_time DESC, t.id DESC
            """)
    List<Task> findAll();

    /** 根据所属项目查询任务，供任务拆解页展示项目任务。 */
    @Select("""
            SELECT
                t.id, t.project_id AS projectId, t.parent_id AS parentId,
                t.title, t.description, t.assignee_id AS assigneeId,
                assignee.real_name AS assigneeName, t.creator_id AS creatorId,
                creator.real_name AS creatorName, p.name AS projectName,
                t.status, t.priority, t.due_date AS dueDate,
                t.ai_suggestion AS aiSuggestion, t.create_time AS createTime
            FROM task_info t
            INNER JOIN project_info p ON p.id = t.project_id
            LEFT JOIN sys_user assignee ON assignee.id = t.assignee_id
            LEFT JOIN sys_user creator ON creator.id = t.creator_id
            WHERE t.project_id = #{projectId}
            ORDER BY t.create_time DESC, t.id DESC
            """)
    List<Task> findByProjectId(Long projectId);

    /** 保存新任务，并让 MySQL 自动生成主键和创建时间。 */
    @Insert("""
            INSERT INTO task_info
                (project_id, parent_id, title, description, assignee_id,
                 creator_id, status, priority, due_date, ai_suggestion)
            VALUES
                (#{projectId}, #{parentId}, #{title}, #{description}, #{assigneeId},
                 #{creatorId}, #{status}, #{priority}, #{dueDate}, #{aiSuggestion})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    int insert(Task task);

    /** 修改任务全部业务字段，负责人可用于任务新增后的完整编辑。 */
    @Update("""
            UPDATE task_info
            SET project_id = #{projectId}, parent_id = #{parentId}, title = #{title},
                description = #{description}, assignee_id = #{assigneeId}, status = #{status},
                priority = #{priority}, due_date = #{dueDate}, ai_suggestion = #{aiSuggestion}
            WHERE id = #{id}
            """)
    int update(Task task);

    /** 只修改任务状态，供成员更新自己任务状态和负责人快捷操作使用。 */
    @Update("UPDATE task_info SET status = #{status} WHERE id = #{id}")
    int updateStatus(Task task);

    /** 删除任务；若任务已有 task_log 或 task_summary，数据库外键会阻止误删。 */
    @Delete("DELETE FROM task_info WHERE id = #{id}")
    int deleteById(Long id);
}
