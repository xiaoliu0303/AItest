package com.studyroom.booking.config;

import com.studyroom.booking.security.JwtAuthenticationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // 禁用 CSRF（API 使用 JWT）
            .csrf().disable()
            // 无状态会话
            .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            .and()
            // 请求授权
            .authorizeRequests()
            // 登录注册放行
            .antMatchers("/api/auth/**").permitAll()
            // 静态资源放行
            .antMatchers("/", "/login.html", "/register.html", "/index.html").permitAll()
            .antMatchers("/css/**", "/js/**", "/pages/**", "/images/**").permitAll()
            // OPTIONS 预检请求放行
            .antMatchers(HttpMethod.OPTIONS, "/**").permitAll()
            // 管理接口需要 ADMIN
            .antMatchers("/api/admin/**").hasRole("ADMIN")
            // 其他 API 需要认证
            .antMatchers("/api/**").authenticated()
            .anyRequest().permitAll()
            .and()
            // 添加 JWT 过滤器
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
