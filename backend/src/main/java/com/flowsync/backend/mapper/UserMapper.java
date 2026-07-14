package com.flowsync.backend.mapper;

import com.flowsync.backend.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/**
 * 文件功能：访问 sys_user，支撑登录、个人资料和修改密码业务。
 * 文件联系：AuthService/UserService 调用本 Mapper；SQL 查询用户时保留 password 仅供后端校验，
 * 返回前端前由 Service 清空敏感字段；MemberMapper 负责公开成员列表，职责不同。
 */
@Mapper
public interface UserMapper {
    /** 按用户名查询登录用户。 */
    @Select("SELECT id, username, password, real_name AS realName, role, phone, email, create_time AS createTime FROM sys_user WHERE username = #{username}")
    User findByUsername(String username);

    /** 按主键查询当前用户个人资料。 */
    @Select("SELECT id, username, password, real_name AS realName, role, phone, email, create_time AS createTime FROM sys_user WHERE id = #{id}")
    User findById(Long id);

    /** 修改用户基本资料，不修改账号和角色。 */
    @Update("UPDATE sys_user SET real_name = #{realName}, phone = #{phone}, email = #{email} WHERE id = #{id}")
    int updateProfile(User user);

    /** 验证旧密码后更新新密码。 */
    @Update("UPDATE sys_user SET password = #{newPassword} WHERE id = #{id} AND password = #{oldPassword}")
    int updatePassword(@Param("id") Long id, @Param("oldPassword") String oldPassword, @Param("newPassword") String newPassword);
}
