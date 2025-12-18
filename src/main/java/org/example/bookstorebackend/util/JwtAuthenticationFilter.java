package org.example.bookstorebackend.util;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.example.bookstorebackend.util.JwtUtil;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

/**
 * JWT认证过滤器：拦截请求并完成Token校验、身份注入（适配jjwt 0.9.1 + 静态JwtUtil）
 * 修复点：
 * 1. 完善认证对象注入逻辑，标记为已认证
 * 2. 清空SecurityContext避免匿名上下文覆盖
 * 3. 统一角色大小写，确保权限匹配
 * 4. 强化日志输出，便于排查
 */
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    /**
     * 核心过滤逻辑
     */
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String path = request.getRequestURI();
        log.info("JWT过滤器拦截到请求：{}", path); // 确认过滤器执行

        // 1. 从请求头提取Token
        String authHeader = request.getHeader("Authorization");
        log.info("请求头Authorization：{}", authHeader);
        String jwtToken = null;
        String userId = null;
        String userRole = null;

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            jwtToken = authHeader.substring(7);
            log.info("提取到Token：{}", jwtToken.substring(0, Math.min(jwtToken.length(), 20)) + "...");
            try {
                // 解析Token中的用户ID和角色
                userId = JwtUtil.extractUserId(jwtToken);
                userRole = JwtUtil.extractRole(jwtToken);
                log.info("Token解析结果：userId={}, role={}", userId, userRole);
            } catch (ExpiredJwtException e) {
                log.warn("Token已过期：{}", e.getMessage());
            } catch (UnsupportedJwtException e) {
                log.warn("Token格式不支持：{}", e.getMessage());
            } catch (MalformedJwtException e) {
                log.warn("Token格式错误（被篡改）：{}", e.getMessage());
            } catch (IllegalArgumentException e) {
                log.warn("Token参数非法（空/无效）：{}", e.getMessage());
            } catch (Exception e) {
                log.error("Token解析失败", e);
            }
        } else {
            log.warn("请求头无有效Token，Authorization格式：{}", authHeader);
        }

        // 2. 核心：Token有效 + 未认证 → 注入认证信息到Security上下文
        if (userId != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            log.info("开始验证Token并注入认证信息");
            if (JwtUtil.validateToken(jwtToken)) {
                // 2.1 统一角色大小写，避免权限匹配失败（如user→USER）
                String role = (userRole == null || userRole.isEmpty()) ? "USER" : userRole.toUpperCase();
                // 2.2 封装权限：Spring Security hasRole("USER") 需要ROLE_前缀
                SimpleGrantedAuthority userAuthority = new SimpleGrantedAuthority("ROLE_" + role);
                log.info("封装用户权限：{}", userAuthority.getAuthority());

                // 2.3 构建认证对象（第三个参数传权限列表=标记为已认证）
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        userId,        // 认证主体（用户ID）
                        null,          // 凭证（JWT认证无需密码，传null）
                        Collections.singletonList(userAuthority) // 权限列表（非空=已认证）
                );

                // 2.4 补充请求细节（IP、会话ID等）
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                // 2.6 清空原有上下文，避免匿名认证覆盖
                SecurityContextHolder.clearContext();
                // 2.7 将认证对象写入Security上下文
                SecurityContextHolder.getContext().setAuthentication(authToken);

                log.info("用户认证信息注入成功：userId={}, 权限={}, 认证状态={}",
                        userId, userAuthority.getAuthority(), authToken.isAuthenticated());
            } else {
                log.warn("Token验证失败（过期/签名错误），拒绝注入认证信息");
            }
        } else {
            log.warn("跳过认证注入：userId={}，已有认证信息={}",
                    userId, SecurityContextHolder.getContext().getAuthentication() != null);
        }

        // 3. 放行请求，继续过滤器链
        filterChain.doFilter(request, response);
    }

    /**
     * 指定不需要过滤的路径（精确匹配，避免模糊匹配误判）
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        String path = request.getRequestURI();
        // 精确匹配公开接口：注册、登录
        boolean isPublicPath = "/api/v1/client/auth/register".equals(path)
                || "/api/v1/client/auth/login".equals(path)
                || "/api/v1/admin/auth/login".equals(path)
                || path.startsWith("/api/v1/client/books"); // 前缀匹配：放行所有/books开头的请求（含带参数的）
        log.debug("请求路径：{}，是否放行过滤器：{}", path, isPublicPath);
        return isPublicPath;
    }
}