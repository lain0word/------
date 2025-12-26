package com.example.prjbackend.utils.security;

import com.example.prjbackend.domain.security.User;
import com.example.prjbackend.domain.security.Role;
import io.jsonwebtoken.*;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class JwtUtil {
    static long expireMs=1000*60*30; //半小时过期 //1000*60*60 *24; // 1天后过期
    static String secretSignature="example.com";
    
    public static String createToken(User user){
        JwtBuilder jwtBuilder= Jwts.builder();
        
        // 获取角色名称列表
        String roleNames = "";
        if (user.getRoles() != null && !user.getRoles().isEmpty()) {
            roleNames = user.getRoles().stream()
                .map(Role::getRole)
                .collect(Collectors.joining(","));
        }
        
        return jwtBuilder.setHeaderParam("typ","JWT")
                .setHeaderParam("alg","HS256")
                .claim("username", user.getUsername())
                .claim("roles", roleNames)
                .setSubject("drug-app")
                .setExpiration(new Date(System.currentTimeMillis()+expireMs))
                .setId(UUID.randomUUID().toString())
                .signWith(SignatureAlgorithm.HS256,secretSignature)
                .compact();
    }

    public static boolean isValidToken(String token) {
        try{
            Jws<Claims> claimsJws
                    = Jwts.parser().setSigningKey(secretSignature).parseClaimsJws(token);
            System.out.println(claimsJws.getBody().get("username"));
        }catch (Exception e){
            return false;
        }
        return true;
    }

    public static String verifyToken(String token) {
        try{
            Jws<Claims> claimsJws
                    = Jwts.parser().setSigningKey(secretSignature).parseClaimsJws(token);
            Claims body = claimsJws.getBody();
            Date expiration = body.getExpiration();
            long gap=expiration.getTime()-System.currentTimeMillis();
            if(gap<0){
                return null;
            }else if(gap<expireMs*0.1){  //0.1
                JwtBuilder jwtBuilder= Jwts.builder();
                return jwtBuilder.setHeaderParam("typ","JWT")
                        .setHeaderParam("alg","HS256")
                        .setClaims(body)
                        .setSubject("drug-app")
                        .setExpiration(new Date(System.currentTimeMillis()+expireMs))
                        .setId(UUID.randomUUID().toString())
                        .signWith(SignatureAlgorithm.HS256,secretSignature)
                        .compact();
            }else {
                return token;
            }
        }catch (Exception e){
            return null;
        }
    }
    
    /**
     * 从token中获取用户名
     */
    public static String getUsernameFromToken(String token) {
        try {
            Claims claims = Jwts.parser()
                    .setSigningKey(secretSignature)
                    .parseClaimsJws(token)
                    .getBody();
            return claims.get("username", String.class);
        } catch (Exception e) {
            return null;
        }
    }
    
    /**
     * 从token中获取用户角色
     */
    public static List<String> getRolesFromToken(String token) {
        try {
            Claims claims = Jwts.parser()
                    .setSigningKey(secretSignature)
                    .parseClaimsJws(token)
                    .getBody();
            String roles = claims.get("roles", String.class);
            if (roles != null && !roles.isEmpty()) {
                return List.of(roles.split(","));
            }
            return List.of();
        } catch (Exception e) {
            return List.of();
        }
    }
    
    /**
     * 检查用户是否具有特定角色
     */
    public static boolean hasRole(String token, String role) {
        List<String> roles = getRolesFromToken(token);
        return roles.contains(role);
    }
    
    /**
     * 验证token是否有效
     */
    public static boolean validateToken(String token, UserDetails userDetails) {
        final String username = getUsernameFromToken(token);
        return (username != null && username.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }
    
    /**
     * 检查token是否过期
     */
    private static boolean isTokenExpired(String token) {
        try {
            Claims claims = Jwts.parser()
                    .setSigningKey(secretSignature)
                    .parseClaimsJws(token)
                    .getBody();
            Date expiration = claims.getExpiration();
            return expiration.before(new Date());
        } catch (Exception e) {
            return true;
        }
    }
}
