package com.example.lhubackend.config;

import com.example.lhubackend.security.JwtAuthenticationEntryPoint;
import com.example.lhubackend.security.JwtAuthenticationFilter;
import com.example.lhubackend.service.CustomUserDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;
    private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    http
        // 啟用 Spring Security 的 CORS 支援，讓 403/預檢也能帶上 CORS 標頭
        .cors(Customizer.withDefaults())
        .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(authz -> authz
                        // 公開端點
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/api/captcha/**").permitAll()
                        .requestMatchers("/api/hello", "/api/health", "/api/database/**").permitAll()
                        .requestMatchers("/api/users/init-admin").permitAll() // 管理員初始化端點
                        .requestMatchers("/api/users/debug-db").permitAll() // 資料庫除錯端點
            .requestMatchers("/api/admin/tools/**").permitAll() // 管理員工具端點（一次性開放以便修復）
                        .requestMatchers("/api/orders/admin").permitAll() // 管理員訂單查詢端點（暫時開放）
                        .requestMatchers("/api/admin/fix-unicode-complete").permitAll() // 完整 Unicode 修復端點（一次性開放）
                        .requestMatchers("/api/admin/fix-user-schema").permitAll() // 用戶表結構重構端點（一次性開放）
                        .requestMatchers("/api/admin/fix-hibernate-ddl-issues").permitAll() // Hibernate DDL 問題修復端點（一次性開放）
                        .requestMatchers("/api/admin/debug-login").permitAll() // 登入調試端點（一次性開放）
                        .requestMatchers("/api/test/**").permitAll() // 測試端點（用於 BCrypt 調試）
                        .requestMatchers("/actuator/**").permitAll()
                        .requestMatchers("/h2-console/**").permitAll()
                        // Swagger/OpenAPI 端點 - 完整白名單
                        .requestMatchers("/swagger-ui/**", "/v3/api-docs/**", "/swagger-ui.html").permitAll()
                        .requestMatchers("/swagger-resources/**", "/webjars/**").permitAll()
                        // 靜態資源 - 允許所有 HTML 和靜態文件訪問
                        .requestMatchers("/**/*.html", "/static/**", "/css/**", "/js/**", "/images/**", "/*.html").permitAll()
                        // 需要認證的端點 - 基於 RBAC 角色權限控制
                        // R1-R4: 後台管理功能 (系統管理員、校級管理員、單位管理員、教師職員)
                        .requestMatchers("/api/repairs/**").hasAnyRole("SYSTEM_ADMIN", "CAMPUS_ADMIN", "DEPARTMENT_ADMIN", "TEACHER_STAFF", "STUDENT", "ADMIN", "USER")  // 報修 API
                        .requestMatchers("/api/users/**").hasAnyRole("SYSTEM_ADMIN", "CAMPUS_ADMIN", "DEPARTMENT_ADMIN", "ADMIN", "USER")  // 用戶管理
                        .requestMatchers("/api/students/**").hasAnyRole("SYSTEM_ADMIN", "CAMPUS_ADMIN", "DEPARTMENT_ADMIN", "TEACHER_STAFF", "STUDENT", "ADMIN", "USER")  // 學生 QR Code API
                        .requestMatchers("/api/polls/**").hasAnyRole("SYSTEM_ADMIN", "CAMPUS_ADMIN", "DEPARTMENT_ADMIN", "TEACHER_STAFF", "STUDENT", "ADMIN", "USER")  // 投票 API
                        .requestMatchers("/api/market/**").hasAnyRole("SYSTEM_ADMIN", "CAMPUS_ADMIN", "DEPARTMENT_ADMIN", "STUDENT", "ADMIN", "USER")  // 市集 API
                        .requestMatchers("/api/comments/**").hasAnyRole("SYSTEM_ADMIN", "CAMPUS_ADMIN", "DEPARTMENT_ADMIN", "TEACHER_STAFF", "STUDENT", "ADMIN", "USER")  // 留言 API
                        .requestMatchers("/lhu/api/posts/**").hasAnyRole("SYSTEM_ADMIN", "CAMPUS_ADMIN", "DEPARTMENT_ADMIN", "TEACHER_STAFF", "STUDENT", "ADMIN", "USER")  // 新的留言管理 API
                        .requestMatchers("/lhu/api/market-items/**").hasAnyRole("SYSTEM_ADMIN", "CAMPUS_ADMIN", "DEPARTMENT_ADMIN", "STUDENT", "ADMIN", "USER")  // 新的市集管理 API
                        .anyRequest().authenticated()
                )
                .exceptionHandling(ex -> ex.authenticationEntryPoint(jwtAuthenticationEntryPoint))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        // 允許 H2 控制台的 frame
        http.headers(headers -> headers
                .frameOptions(frameOptions -> frameOptions.sameOrigin())
        );

        return http.build();
    }
}
