package com.flowsync.backend.controller;

import com.flowsync.backend.common.ApiResponse;
import com.flowsync.backend.entity.User;
import com.flowsync.backend.service.UserService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

/**
 * 文件功能：实现需求书规定的简化登录接口。
 * 文件联系：login.js 调用 /api/auth/login；UserService 查询 sys_user；
 * 成功后返回不含密码的用户信息和简单 token，前端保存到 sessionStorage。
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserService userService;
    public AuthController(UserService userService) { this.userService = userService; }

    /** POST /api/auth/login：明文校验用户名密码并生成教学用 token。 */
    @PostMapping("/login")
    public ApiResponse<Map<String, Object>> login(@RequestBody Map<String, String> body) {
        User user = userService.login(body.get("username"), body.get("password"));
        return ApiResponse.success(Map.of("user", user, "token", UUID.randomUUID().toString()));
    }
}
