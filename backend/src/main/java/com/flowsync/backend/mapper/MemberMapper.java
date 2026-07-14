package com.flowsync.backend.mapper;

import com.flowsync.backend.entity.Member;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 文件功能：查询 sys_user 中可供成员页面展示的用户资料。
 *
 * 业务联系：
 * - MemberService 调用本 Mapper；
 * - SQL 只选择安全展示字段，不查询 password；
 * - MemberController 将结果返回给 Members.vue；
 * - 成员与项目、任务的负责人关联都通过用户 id 建立。
 */
@Mapper
public interface MemberMapper {

    /** 查询成员列表，按创建时间倒序返回。 */
    @Select("""
            SELECT
                id,
                username,
                real_name AS realName,
                role,
                phone,
                email,
                create_time AS createTime
            FROM sys_user
            ORDER BY create_time DESC, id DESC
            """)
    List<Member> findAll();
}
