package com.example.prjbackend.domain.security;

import lombok.Data;
import java.util.List;

@Data
public class User {
    Long id;
    String username;
    String password;
    Boolean active;
    String token;
    List<Role> roles;
    Boolean isAdmin;  // 新增：是否为管理员
}
