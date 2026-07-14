package com.flowsync.backend.controller;

import com.flowsync.backend.common.ApiResponse;
import com.flowsync.backend.entity.User;
import com.flowsync.backend.service.UserService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 文件功能：提供个人资料和修改密码接口。
 * 文件联系：Profile.vue 通过 profile.js 调用；request.js 自动传 currentUserId；
 * UserService 负责查询/更新 sys_user，并保证密码不返回前端。
 */
@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;
    public UserController(UserService userService) { this.userService = userService; }

    /** GET /api/users/{id}：查看当前登录用户资料。 */
    @GetMapping("/{id}")
    public ApiResponse<User> profile(@PathVariable Long id) { return ApiResponse.success(userService.getProfile(id)); }

    /** PUT /api/users/{id}：修改姓名、电话、邮箱。 */
    @PutMapping("/{id}")
    public ApiResponse<User> updateProfile(@PathVariable Long id, @RequestBody User user) {
        return ApiResponse.success("个人资料更新成功", userService.updateProfile(id, user));
    }

    /** POST /api/users/update-password：验证旧密码并更新新密码。 */
    @PostMapping("/update-password")
    public ApiResponse<Void> updatePassword(@RequestParam Long currentUserId, @RequestBody Map<String, String> body) {
        userService.updatePassword(currentUserId, body.get("oldPassword"), body.get("newPassword"));
        return ApiResponse.success("密码修改成功", null);
    }
}
