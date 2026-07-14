package com.flowsync.backend.service;

import com.flowsync.backend.entity.User;
import com.flowsync.backend.mapper.UserMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 文件功能：处理认证和个人信息业务，符合需求书的简化明文认证方案。
 * 文件联系：AuthController/UserController 调用本 Service；本 Service 调用 UserMapper；
 * 前端 login/profile API 将用户信息保存到 sessionStorage，并由 request.js 发送 currentUserId。
 */
@Service
public class UserService {
    private final UserMapper userMapper;
    public UserService(UserMapper userMapper) { this.userMapper = userMapper; }

    /** 登录并返回不含密码的用户信息。 */
    public User login(String username, String password) {
        User user = userMapper.findByUsername(username);
        if (user == null || !user.getPassword().equals(password)) throw new IllegalArgumentException("用户名或密码错误");
        user.setPassword(null);
        return user;
    }

    /** 查询个人资料，返回前清除密码。 */
    public User getProfile(Long id) {
        if (id == null) throw new IllegalArgumentException("当前用户不能为空");
        User user = userMapper.findById(id);
        if (user == null) throw new IllegalArgumentException("用户不存在");
        user.setPassword(null);
        return user;
    }

    /** 保存真实姓名、电话和邮箱。 */
    public User updateProfile(Long id, User input) {
        User current = userMapper.findById(id);
        if (current == null) throw new IllegalArgumentException("用户不存在");
        if (!StringUtils.hasText(input.getRealName())) throw new IllegalArgumentException("真实姓名不能为空");
        current.setRealName(input.getRealName());
        current.setPhone(input.getPhone());
        current.setEmail(input.getEmail());
        userMapper.updateProfile(current);
        current.setPassword(null);
        return current;
    }

    /** 验证旧密码并更新新密码。 */
    public void updatePassword(Long id, String oldPassword, String newPassword) {
        if (!StringUtils.hasText(oldPassword) || !StringUtils.hasText(newPassword)) throw new IllegalArgumentException("新旧密码不能为空");
        if (userMapper.updatePassword(id, oldPassword, newPassword) == 0) throw new IllegalArgumentException("旧密码不正确或用户不存在");
    }
}
