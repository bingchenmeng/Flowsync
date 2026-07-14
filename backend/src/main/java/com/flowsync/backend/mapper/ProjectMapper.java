package com.flowsync.backend.mapper;

import com.flowsync.backend.entity.Project;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 文件功能：负责项目管理与 project_info 表之间的数据读写。
 *
 * 业务联系：
 * - ProjectService 调用本 Mapper，统一组织项目校验后的数据库操作；
 * - 项目负责人通过 owner_id 关联 sys_user；
 * - 项目进度通过 task_info 和 task_log 动态计算；
 * - ProjectController 将这些操作暴露给前端 project.js。
 *
 * 职责边界：这里只负责 SQL 和结果映射，不负责 HTTP、提示信息和业务校验。
 */
@Mapper
public interface ProjectMapper {

    /** 查询项目列表，并补充负责人姓名与任务进度。 */
    @Select("""
            SELECT p.id, p.name, p.description, p.status, p.priority,
                   u.real_name AS owner, p.owner_id AS ownerId,
                   p.start_date AS startDate, p.end_date AS endDate,
                   p.create_time AS createTime,
                   COALESCE(ROUND(AVG(latest_log.progress_percent)), 0) AS progress
            FROM project_info p
            LEFT JOIN sys_user u ON u.id = p.owner_id
            LEFT JOIN task_info t ON t.project_id = p.id
            LEFT JOIN (
                SELECT l.task_id, l.progress_percent
                FROM task_log l
                INNER JOIN (
                    SELECT task_id, MAX(id) AS latest_id
                    FROM task_log GROUP BY task_id
                ) latest ON latest.latest_id = l.id
            ) latest_log ON latest_log.task_id = t.id
            GROUP BY p.id, p.name, p.description, p.status, p.priority,
                     u.real_name, p.owner_id, p.start_date, p.end_date, p.create_time
            ORDER BY p.create_time DESC, p.id DESC
            """)
    List<Project> findAll();

    /** 新建项目；id 和 create_time 由数据库自动生成。 */
    @Insert("""
            INSERT INTO project_info
                (name, description, status, priority, owner_id, start_date, end_date)
            VALUES
                (#{name}, #{description}, #{status}, #{priority}, #{ownerId}, #{startDate}, #{endDate})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    int insert(Project project);

    /** 修改项目基础信息，不修改由任务日志计算的 progress 展示字段。 */
    @Update("""
            UPDATE project_info
            SET name = #{name}, description = #{description}, status = #{status},
                priority = #{priority}, owner_id = #{ownerId}, start_date = #{startDate},
                end_date = #{endDate}
            WHERE id = #{id}
            """)
    int update(Project project);

    /** 删除项目；数据库外键会阻止仍有关联任务的项目被误删。 */
    @Delete("DELETE FROM project_info WHERE id = #{id}")
    int deleteById(Long id);
}
