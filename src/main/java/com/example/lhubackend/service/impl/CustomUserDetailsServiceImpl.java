package com.example.lhubackend.service.impl;

import com.example.lhubackend.entity.User;
import com.example.lhubackend.repository.UserRepository;
import com.example.lhubackend.security.CustomUserDetails;
import com.example.lhubackend.service.CustomUserDetailsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomUserDetailsServiceImpl implements CustomUserDetailsService {

    private final UserRepository userRepository;

    @Override
    public CustomUserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.debug("Loading user by studentId: {}", username);
        
        // 現在 loadUserByUsername 中的 username 參數實際上是學號
        User user = userRepository.findByStudentId(username)
                .orElseThrow(() -> new UsernameNotFoundException("用戶不存在: " + username));
        
        return new CustomUserDetails(user);
    }
}
