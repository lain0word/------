package com.example.prjbackend.controller.security;

import com.example.prjbackend.common.core.domain.AjaxResult;
import com.example.prjbackend.domain.security.User;
import com.example.prjbackend.service.security.UserService;
import com.example.prjbackend.utils.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/user")
public class UserController {
    @Autowired
    UserService userService;
    
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    
    @PostMapping("/login")
    public AjaxResult login(@RequestBody User userForm){
        User user=userService.getUserByUsername(userForm.getUsername());
        if(user==null){
            return AjaxResult.error("用户不存在");
        }
        // 使用BCrypt验证密码
        if(!passwordEncoder.matches(userForm.getPassword(), user.getPassword())){
            return AjaxResult.error("输入密码有误");
        }
        
        // 获取用户角色
        user.setRoles(userService.getUserRoles(user.getId()));
        
        String token= JwtUtil.createToken(user);
        user.setToken(token);
        user.setPassword(null);
        return AjaxResult.success(user);
    }

    @GetMapping("/token/isValid")
    public AjaxResult isValid(String token){ //axios.get("/token/isValid",{params:{ token:token}})
        //return JwtUtil.isValidToken(token);  //  resp.data
        String tokenRtn=JwtUtil.verifyToken(token);
        String msg;
        if(tokenRtn==null){
            msg="token过期或无效";
        }else if(token.equals(tokenRtn)){
            msg="token有效,无需续时";
        }else{
            msg="token有效,已续时";
        }
        return AjaxResult.success(msg,tokenRtn);
    }
    
    @PostMapping("/register")
    public AjaxResult register(@RequestBody User userForm) {
        try {
            // 设置默认激活状态
            userForm.setActive(true);
            int result = userService.registerUser(userForm);
            if (result > 0) {
                return AjaxResult.success("注册成功");
            } else {
                return AjaxResult.error("注册失败");
            }
        } catch (RuntimeException e) {
            return AjaxResult.error(e.getMessage());
        } catch (Exception e) {
            return AjaxResult.error("注册过程中发生错误: " + e.getMessage());
        }
    }
    
    /**
     * 获取所有用户列表（仅管理员）
     */
    @GetMapping("/list")
    @PreAuthorize("hasRole('ROLE_admin')")
    public AjaxResult getAllUsers() {
        try {
            List<User> users = userService.getAllUsers();
            return AjaxResult.success(users);
        } catch (Exception e) {
            return AjaxResult.error("获取用户列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 更新用户角色（仅管理员）
     */
    @PutMapping("/{userId}/role")
    @PreAuthorize("hasRole('ROLE_admin')")
    public AjaxResult updateUserRole(@PathVariable Long userId, @RequestBody Map<String, Boolean> roleData) {
        try {
            Boolean isAdmin = roleData.get("isAdmin");
            if (isAdmin == null) {
                return AjaxResult.error("参数错误");
            }
            
            int result = userService.updateUserRole(userId, isAdmin);
            if (result > 0) {
                String message = isAdmin ? "已分配管理员权限" : "已撤销管理员权限";
                return AjaxResult.success(message);
            } else {
                return AjaxResult.error("更新失败");
            }
        } catch (Exception e) {
            return AjaxResult.error("更新用户角色失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取用户详情（仅管理员）
     */
    @GetMapping("/{userId}")
    @PreAuthorize("hasRole('ROLE_admin')")
    public AjaxResult getUserById(@PathVariable Long userId) {
        try {
            User user = userService.getUserWithRoles(userId);
            if (user != null) {
                // 不返回密码
                user.setPassword(null);
                return AjaxResult.success(user);
            } else {
                return AjaxResult.error("用户不存在");
            }
        } catch (Exception e) {
            return AjaxResult.error("获取用户详情失败: " + e.getMessage());
        }
    }
}
