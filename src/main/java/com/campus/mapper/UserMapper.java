package com.campus.mapper;

import com.campus.entity.User;
import org.apache.ibatis.annotations.*;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface UserMapper {

    @Insert("INSERT INTO t_user(username, password, role, status, real_name, phone) " +
            "VALUES (#{username}, #{password}, #{role}, #{status}, #{realName}, #{phone})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(User user);

    @Select("SELECT * FROM t_user WHERE username = #{username}")
    User selectByUsername(String username);

    @Select("SELECT * FROM t_user WHERE id = #{id}")
    User selectById(Long id);

    @Select("SELECT * FROM t_user WHERE role = #{role} ORDER BY id")
    List<User> selectByRole(String role);

    @Select("SELECT * FROM t_user WHERE status = #{status} ORDER BY create_time ASC")
    List<User> selectByStatus(String status);

    @Select("SELECT * FROM t_user ORDER BY id")
    List<User> selectAll();

    /** 排除指定状态的用户列表(用于"全部用户"不显示"待审核"注册) */
    @Select("SELECT * FROM t_user WHERE status != #{status} ORDER BY id")
    List<User> selectAllExcludingStatus(String status);

    @Select("SELECT * FROM t_user WHERE role = #{role} AND status != #{status} ORDER BY id")
    List<User> selectByRoleExcludingStatus(@Param("role") String role, @Param("status") String status);

    @Update("UPDATE t_user SET status = #{status} WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") String status);

    @Update("UPDATE t_user SET password = #{password} WHERE id = #{id}")
    int updatePassword(@Param("id") Long id, @Param("password") String password);

    @Update("UPDATE t_user SET last_login = #{lastLogin} WHERE id = #{id}")
    int updateLastLogin(@Param("id") Long id, @Param("lastLogin") LocalDateTime lastLogin);

    /** 同步真实姓名(编辑医生档案时使用) */
    @Update("UPDATE t_user SET real_name = #{realName} WHERE id = #{id}")
    int updateRealName(@Param("id") Long id, @Param("realName") String realName);

    /** 删除用户(审核不通过时删除其注册申请) */
    @Delete("DELETE FROM t_user WHERE id = #{id}")
    int deleteById(Long id);
}
