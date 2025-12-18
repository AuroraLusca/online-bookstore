package org.example.bookstorebackend.config;

import org.example.bookstorebackend.util.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 禁用CSRF（API接口无需）
                .csrf(csrf -> csrf.disable())
                // 禁用匿名认证（核心：避免覆盖JWT认证信息）
                .anonymous(anonymous -> anonymous.disable())
                // 禁用HTTP Basic认证（避免干扰）
                .httpBasic(httpBasic -> httpBasic.disable())
                // 禁用表单登录（API接口无需）
                .formLogin(form -> form.disable())
                // 权限配置
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/v1/client/auth/register", "/api/v1/client/auth/login","/api/v1/client/books/**","/api/v1/admin/auth/login").permitAll()
                        // hasRole("USER") 匹配 ROLE_USER（过滤器中已加前缀）
                        .requestMatchers("/api/v1/client/auth/profile").hasRole("USER")
                        .anyRequest().authenticated()
                )
                // 添加JWT过滤器（优先级最高）
                .addFilterBefore(new JwtAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}