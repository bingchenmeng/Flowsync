package com.flowsync.backend.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 文件功能：表示项目管理页面需要的项目数据。
 *
 * 业务联系：
 * - ProjectMapper 将 project_info 与 sys_user、task_log 的查询结果映射到本对象；
 * - ProjectService 将数据库查询结果交给 ProjectController；
 * - ProjectController 将本对象列表转换为 JSON；
 * - 前端 project.js、Home.vue、Project.vue、Progress.vue 使用这些字段展示项目。
 *
 * 说明：
 * - owner 是负责人姓名，来自 sys_user.real_name，不是 project_info 的原始字段；
 * - progress 是根据任务最新进度计算出的展示字段，不直接存储在 project_info 中；
 * - ownerId、description、日期字段保留，方便后续实现项目详情和增删改接口。
 */
public class Project {

    private Long id;
    private String name;
    private String description;
    private String status;
    private String priority;
    private Long ownerId;
    private String owner;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDateTime createTime;
    private Integer progress;

    public Project() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public String getOwner() {
        return owner;
    }

    public void setOwner(String owner) {
        this.owner = owner;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public Integer getProgress() {
        return progress;
    }

    public void setProgress(Integer progress) {
        this.progress = progress;
    }
}
