//package org.example.bookstorebackend.config;
//
//import org.springframework.context.annotation.Configuration;
//import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
//import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
//
//@Configuration
//public class WebConfig implements WebMvcConfigurer {
//
//    @Override
//    public void addInterceptors(InterceptorRegistry registry) {
//        // 注册权限拦截器
//        registry.addInterceptor(new AuthInterceptor())
//                .addPathPatterns("/api/v1/client/**", "/api/v1/admin/**") // 需要拦截的接口
//                .excludePathPatterns(
//                        "/api/v1/client/auth/login",
//                        "/api/v1/client/auth/register" // 匿名可访问的接口
//                );
//    }
//}