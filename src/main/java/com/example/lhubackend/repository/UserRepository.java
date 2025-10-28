package com.example.lhubackend.repository;

import com.example.lhubackend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByUsername(String username); // 根據姓名查詢（保留）
    
    Optional<User> findByEmail(String email);
    
    Optional<User> findByStudentId(String studentId); // 根據學號查詢（登入用）
    
    boolean existsByUsername(String username);
    
    boolean existsByEmail(String email);
    
    boolean existsByStudentId(String studentId);
}
