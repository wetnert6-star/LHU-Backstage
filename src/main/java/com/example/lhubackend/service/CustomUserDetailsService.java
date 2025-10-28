package com.example.lhubackend.service;

import com.example.lhubackend.security.CustomUserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

public interface CustomUserDetailsService extends UserDetailsService {
    
    @Override
    CustomUserDetails loadUserByUsername(String username) throws UsernameNotFoundException;
}
