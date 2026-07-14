package com.flowsync.backend.entity;

import java.time.LocalDateTime;

/**
 * 文件功能：承载成员列表页面需要的安全用户信息。
 *
 * 业务联系：
 * - MemberMapper 从 sys_user 查询成员资料；
 * - MemberService 负责成员查询业务；
 * - MemberController 将结果提供给前端 Members.vue；
 * - 本对象明确不包含 password，避免敏感字段返回浏览器。
 */
public class Member {

    private Long id;
    private String username;
    private String realName;
    private String role;
    private String phone;
    private String email;
    private LocalDateTime createTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getRealName() { return realName; }
    public void setRealName(String realName) { this.realName = realName; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}
