package com.flowsync.backend.controller;

import com.flowsync.backend.common.ApiResponse;
import com.flowsync.backend.entity.Member;
import com.flowsync.backend.service.MemberService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 文件功能：提供 /api/users 成员查询接口。
 * 文件联系：member.js -> 本控制器 -> MemberService -> MemberMapper -> sys_user；
 * 返回 Member 安全对象，不返回 password，供成员列表和负责人选择复用。
 */
@RestController
@RequestMapping("/api/users")
public class MemberController {
    private final MemberService memberService;
    public MemberController(MemberService memberService) { this.memberService = memberService; }

    /** GET /api/users：所有登录用户可查看成员信息。 */
    @GetMapping
    public ApiResponse<List<Member>> list() { return ApiResponse.success(memberService.getMemberList()); }
}
