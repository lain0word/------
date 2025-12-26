package com.example.prjbackend.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordEncoderUtil {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        
        // 为管理员用户 'admin' 和密码 '12345' 生成加密密码
        String adminPassword = "12345";
        String encodedAdminPassword = encoder.encode(adminPassword);
        System.out.println("Admin user 'admin' encoded password: " + encodedAdminPassword);
        
        // 为普通用户 'bob' 和密码 '123' 生成加密密码
        String bobPassword = "123";
        String encodedBobPassword = encoder.encode(bobPassword);
        System.out.println("Bob user 'bob' encoded password: " + encodedBobPassword);
        
        // 为测试新用户生成默认密码
        String defaultPassword = "123456";
        String encodedDefaultPassword = encoder.encode(defaultPassword);
        System.out.println("Default encoded password: " + encodedDefaultPassword);
    }
}