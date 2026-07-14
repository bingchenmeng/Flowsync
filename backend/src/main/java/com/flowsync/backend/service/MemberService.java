package com.flowsync.backend.service;

import com.flowsync.backend.entity.Member;
import com.flowsync.backend.mapper.MemberMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 文件功能：组织成员列表查询业务。
 *
 * 业务联系：
 * - MemberController 接收前端成员查询请求；
 * - 本 Service 调用 MemberMapper 获取 sys_user 数据；
 * - 查询结果供 Members.vue 展示；
 * - 后续邀请成员、修改角色等业务应继续在此层校验和编排。
 */
@Service
public class MemberService {

    private final MemberMapper memberMapper;

    public MemberService(MemberMapper memberMapper) {
        this.memberMapper = memberMapper;
    }

    /** 获取成员列表；返回对象不包含密码字段。 */
    public List<Member> getMemberList() {
        return memberMapper.findAll();
    }
}
