package com.example.prjbackend.mapper.security;

import com.example.prjbackend.domain.security.User;
import com.example.prjbackend.domain.security.Role;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface UserMapper {

    @Select("SELECT id,username,password,active FROM t_user " +
            "where active=1 and username=#{username} ")
    User getUserByUsername(String username);
    
    @Select("SELECT id,username,password,active FROM t_user " +
            "where active=1 and id=#{id} ")
    User getUserById(Long id);
    
    @Insert("INSERT INTO t_user(username, password, active) VALUES(#{username}, #{password}, 1)")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertUser(User user);
    
    @Select("SELECT r.id, r.role FROM t_role r " +
            "JOIN t_user_role ur ON r.id = ur.role_id " +
            "WHERE ur.user_id = #{userId}")
    List<Role> getUserRoles(Long userId);
    
    @Insert("INSERT INTO t_user_role(user_id, role_id) VALUES(#{userId}, #{roleId})")
    int assignRoleToUser(Long userId, Long roleId);
    
    @Select("SELECT id FROM t_role WHERE role = #{roleName}")
    Long getRoleIdByName(String roleName);
    
    /**
     * 获取所有用户
     */
    @Select("SELECT id, username, active FROM t_user WHERE active = 1 ORDER BY id")
    List<User> getAllUsers();
    
    /**
     * 删除用户所有角色
     */
    @Delete("DELETE FROM t_user_role WHERE user_id = #{userId}")
    int deleteUserRoles(Long userId);
}
