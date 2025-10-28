package com.example.lhubackend.service;

import com.example.lhubackend.entity.User;
import com.example.lhubackend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public List<User> getAllUsers() {
        try {
            log.info("Fetching all users from database");
            List<User> users = userRepository.findAll();
            log.info("Successfully fetched {} users", users != null ? users.size() : 0);
            return users != null ? users : new ArrayList<>();
        } catch (Exception e) {
            log.error("Failed to fetch all users from database", e);
            // 返回空列表而不是拋出異常
            return new ArrayList<>();
        }
    }

    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }

    public Optional<User> getUserByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public User createUser(User user) {
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new RuntimeException("Username already exists: " + user.getUsername());
        }
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email already exists: " + user.getEmail());
        }
        return userRepository.save(user);
    }

    public User saveUser(User user) {
        return userRepository.save(user);
    }

    public User updateUser(Long id, User userDetails) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
        
        user.setUsername(userDetails.getUsername());
        user.setEmail(userDetails.getEmail());
        
        return userRepository.save(user);
    }

    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new RuntimeException("User not found with id: " + id);
        }
        userRepository.deleteById(id);
    }

    public User toggleUserStatus(Long id) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
        
        // TODO: 暫時註解掉，等資料庫添加 enabled 欄位後再啟用
        // user.setEnabled(!user.getEnabled());
        return userRepository.save(user);
    }

    public User setUserStatus(Long id, boolean enabled) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
        
        // TODO: 暫時註解掉，等資料庫添加 enabled 欄位後再啟用
        // user.setEnabled(enabled);
        return userRepository.save(user);
    }

    /**
     * 根據使用者名稱查找使用者（為頭像服務提供便利方法）
     */
    public User findByUsername(String username) {
        return userRepository.findByUsername(username).orElse(null);
    }

    /**
     * 根據ID查找使用者（為頭像服務提供便利方法）
     */
    public User findById(Long id) {
        return userRepository.findById(id).orElse(null);
    }
}
