package com.flowsync.backend.mapper;

import com.flowsync.backend.entity.Summary;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 文件功能：负责总结中心与 task_summary 数据表之间的读写。
 *
 * 业务联系：
 * - SummaryService 调用本 Mapper；
 * - 查询时补充项目名称、任务标题和创建人姓名；
 * - SummaryController 将查询结果返回 Summary.vue；
 * - 新增总结时只写入 task_summary，不修改项目和任务主表。
 */
@Mapper
public interface SummaryMapper {

    /** 查询总结列表，按创建时间倒序展示最新总结。 */
    @Select("""
            SELECT
                s.id,
                s.project_id AS projectId,
                p.name AS projectName,
                s.task_id AS taskId,
                t.title AS taskTitle,
                s.summary_type AS summaryType,
                s.content,
                s.created_by AS createdBy,
                u.real_name AS creatorName,
                s.create_time AS createTime
            FROM task_summary s
            INNER JOIN project_info p ON p.id = s.project_id
            LEFT JOIN task_info t ON t.id = s.task_id
            LEFT JOIN sys_user u ON u.id = s.created_by
            ORDER BY s.create_time DESC, s.id DESC
            """)
    List<Summary> findAll();

    /** 保存项目或任务总结，主键和创建时间由数据库生成。 */
    @Insert("""
            INSERT INTO task_summary
                (project_id, task_id, summary_type, content, created_by)
            VALUES
                (#{projectId}, #{taskId}, #{summaryType}, #{content}, #{createdBy})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    int insert(Summary summary);
}
