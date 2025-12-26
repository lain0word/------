package com.example.prjbackend.service.security;

import com.example.prjbackend.domain.security.User;
import com.example.prjbackend.domain.security.Role;
import com.example.prjbackend.mapper.security.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {
    @Autowired
    UserMapper userMapper;
    
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    
    public User getUserByUsername(String username) {
        return userMapper.getUserByUsername(username);
    }
    
    public User getUserById(Long id) {
        return userMapper.getUserById(id);
    }
    
    public List<Role> getUserRoles(Long userId) {
        return userMapper.getUserRoles(userId);
    }
    
    public int registerUser(User user) {
        // 检查用户名是否已存在
        User existingUser = userMapper.getUserByUsername(user.getUsername());
        if (existingUser != null) {
            throw new RuntimeException("用户名已存在");
        }
        
        // 对密码进行加密
        String encodedPassword = passwordEncoder.encode(user.getPassword());
        user.setPassword(encodedPassword);
        
        int result = userMapper.insertUser(user);
        
        if (result > 0) {
            // 根据用户的isAdmin属性分配角色
            Long roleId;
            if (user.getIsAdmin() != null && user.getIsAdmin()) {
                // 如果用户被标记为管理员，分配管理员角色
                roleId = userMapper.getRoleIdByName("ROLE_admin");
            } else {
                // 否则分配普通用户角色
                roleId = userMapper.getRoleIdByName("ROLE_normal");
            }
            
            if (roleId != null) {
                userMapper.assignRoleToUser(user.getId(), roleId);
            }
        }
        
        return result;
    }
    
    /**
     * 获取所有用户
     */
    public List<User> getAllUsers() {
        return userMapper.getAllUsers();
    }
    
    /**
     * 更新用户角色
     */
    @Transactional
    public int updateUserRole(Long userId, Boolean isAdmin) {
        // 先删除用户现有角色
        userMapper.deleteUserRoles(userId);
        
        // 分配新角色
        Long roleId;
        if (isAdmin) {
            roleId = userMapper.getRoleIdByName("ROLE_admin");
        } else {
            roleId = userMapper.getRoleIdByName("ROLE_normal");
        }
        
        if (roleId != null) {
            return userMapper.assignRoleToUser(userId, roleId);
        }
        return 0;
    }
    
    /**
     * 获取用户及角色信息
     */
    public User getUserWithRoles(Long userId) {
        User user = userMapper.getUserById(userId);
        if (user != null) {
            user.setRoles(userMapper.getUserRoles(userId));
        }
        return user;
    }
}
