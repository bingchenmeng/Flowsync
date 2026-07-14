package com.flowsync.backend.service;

import com.flowsync.backend.entity.Task;
import com.flowsync.backend.mapper.TaskMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 文件功能：组织任务模块的业务流程。
 *
 * 业务联系：
 * - TaskController 接收前端请求后调用本类；
 * - 本类负责参数校验、默认业务状态和数据库操作编排；
 * - TaskMapper 负责真正访问 task_info；
 * - Task.vue 与 TaskBreakdown.vue 通过接口使用本类提供的能力。
 *
 * 当前支持：
 * 1. 查询全部任务；
 * 2. 按项目查询任务；
 * 3. 新增任务；
 * 4. 负责人完整编辑任务；
 * 5. 成员通过专用接口更新自己任务的状态；
 * 6. 删除任务。
 */
@Service
public class TaskService {

    private static final String DEFAULT_STATUS = "未开始";
    private static final String DEFAULT_PRIORITY = "中";

    private final TaskMapper taskMapper;

    public TaskService(TaskMapper taskMapper) {
        this.taskMapper = taskMapper;
    }

    /** 获取任务管理页需要的全部任务。 */
    public List<Task> getTaskList() {
        return taskMapper.findAll();
    }

    /** 获取指定项目下的任务，供任务拆解页切换项目。 */
    public List<Task> getTasksByProject(Long projectId) {
        if (projectId == null) {
            throw new IllegalArgumentException("项目编号不能为空");
        }
        return taskMapper.findByProjectId(projectId);
    }

    /**
     * 新增任务。
     * 业务规则：标题和项目必须存在；状态、优先级未填写时使用系统默认值。
     */
    public Task createTask(Task task) {
        if (task == null || !StringUtils.hasText(task.getTitle())) {
            throw new IllegalArgumentException("任务标题不能为空");
        }
        if (task.getProjectId() == null) {
            throw new IllegalArgumentException("所属项目不能为空");
        }
        if (!StringUtils.hasText(task.getStatus())) {
            task.setStatus(DEFAULT_STATUS);
        }
        if (!StringUtils.hasText(task.getPriority())) {
            task.setPriority(DEFAULT_PRIORITY);
        }
        validateTask(task);
        taskMapper.insert(task);
        return task;
    }

    /** 负责人编辑任务全部字段；状态和优先级也由同一处业务规则校验。 */
    public Task updateTask(Long id, Task task) {
        if (task == null || id == null) throw new IllegalArgumentException("任务参数不能为空");
        task.setId(id);
        validateTask(task);
        if (taskMapper.update(task) == 0) throw new IllegalArgumentException("任务不存在");
        return task;
    }

    /** 修改任务状态，状态合法性由业务层统一控制。 */
    public void updateStatus(Long id, String status) {
        if (id == null || !StringUtils.hasText(status)) {
            throw new IllegalArgumentException("任务编号和任务状态不能为空");
        }
        if (!List.of("未开始", "进行中", "已完成").contains(status)) {
            throw new IllegalArgumentException("不支持的任务状态");
        }
        Task task = new Task();
        task.setId(id);
        task.setStatus(status);
        if (taskMapper.updateStatus(task) == 0) {
            throw new IllegalArgumentException("任务不存在或状态未更新");
        }
    }

    /** 复用新增规则校验任务编辑字段。 */
    private void validateTask(Task task) {
        if (!StringUtils.hasText(task.getTitle())) throw new IllegalArgumentException("任务标题不能为空");
        if (task.getProjectId() == null) throw new IllegalArgumentException("所属项目不能为空");
        if (!List.of("未开始", "进行中", "已完成").contains(task.getStatus())) throw new IllegalArgumentException("不支持的任务状态");
        if (!List.of("低", "中", "高").contains(task.getPriority())) throw new IllegalArgumentException("不支持的任务优先级");
    }

    /** 删除任务，数据库外键负责保护已有日志和总结关联的数据。 */
    public void deleteTask(Long id) {
        if (id == null || taskMapper.deleteById(id) == 0) {
            throw new IllegalArgumentException("任务不存在");
        }
    }
}
