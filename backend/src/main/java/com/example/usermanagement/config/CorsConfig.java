package com.example.usermanagement.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

/**
 * 跨域配置类
 * 
 * 跨域配置核心代码解析：
 * 
 * 1. 什么是跨域（CORS）？
 *    - 浏览器的同源策略限制了不同源（协议+域名+端口）之间的资源访问
 *    - 前端(localhost:8081)访问后端(localhost:8080)属于跨域请求
 * 
 * 2. CORS解决方案：
 *    - 服务端设置响应头，允许指定来源的跨域请求
 *    - Access-Control-Allow-Origin: 允许的来源
 *    - Access-Control-Allow-Methods: 允许的HTTP方法
 *    - Access-Control-Allow-Headers: 允许的请求头
 *    - Access-Control-Allow-Credentials: 是否允许携带凭证
 * 
 * 3. Spring Boot跨域配置方式：
 *    方式一：@CrossOrigin注解（Controller级别）
 *    方式二：CorsFilter（全局配置，本文件采用）
 *    方式三：WebMvcConfigurer.addCorsMappings()
 * 
 * @Configuration - 标识为配置类，Spring会自动加载
 */
@Configuration
public class CorsConfig {

    /**
     * 配置CORS过滤器
     * 
     * @Bean - 将方法返回值注册为Spring Bean
     */
    @Bean
    public CorsFilter corsFilter() {
        CorsConfiguration config = new CorsConfiguration();
        
        // 允许的来源（前端地址）
        // 生产环境应配置具体域名，不要使用*
        config.addAllowedOriginPattern("*");
        
        // 允许携带凭证（cookies、authorization headers）
        config.setAllowCredentials(true);
        
        // 允许的HTTP方法
        config.addAllowedMethod("GET");
        config.addAllowedMethod("POST");
        config.addAllowedMethod("PUT");
        config.addAllowedMethod("DELETE");
        config.addAllowedMethod("OPTIONS");
        
        // 允许的请求头
        config.addAllowedHeader("*");
        
        // 预检请求的有效期（秒）
        config.setMaxAge(3600L);

        // 注册配置，对所有路径生效
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        
        return new CorsFilter(source);
    }
}
