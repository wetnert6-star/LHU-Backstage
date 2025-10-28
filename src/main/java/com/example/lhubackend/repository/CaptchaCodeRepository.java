package com.example.lhubackend.repository;

import com.example.lhubackend.entity.CaptchaCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface CaptchaCodeRepository extends JpaRepository<CaptchaCode, Long> {
    
    /**
     * 根據UUID查找驗證碼
     */
    Optional<CaptchaCode> findByUuid(String uuid);
    
    /**
     * 根據UUID查找未使用且未過期的驗證碼
     */
    @Query("SELECT c FROM CaptchaCode c WHERE c.uuid = :uuid AND c.used = false AND c.expiryDate > :now")
    Optional<CaptchaCode> findByUuidAndUsedFalseAndExpiryDateAfter(
            @Param("uuid") String uuid, 
            @Param("now") LocalDateTime now);
    
    /**
     * 標記驗證碼為已使用
     */
    @Modifying
    @Query("UPDATE CaptchaCode c SET c.used = true WHERE c.uuid = :uuid")
    int markAsUsed(@Param("uuid") String uuid);
    
    /**
     * 刪除過期的驗證碼
     */
    @Modifying
    @Query("DELETE FROM CaptchaCode c WHERE c.expiryDate < :now")
    int deleteExpiredCodes(@Param("now") LocalDateTime now);
    
    /**
     * 刪除已使用的驗證碼
     */
    @Modifying
    @Query("DELETE FROM CaptchaCode c WHERE c.used = true")
    int deleteUsedCodes();
    
    /**
     * 統計未過期的驗證碼數量
     */
    @Query("SELECT COUNT(c) FROM CaptchaCode c WHERE c.expiryDate > :now")
    long countActiveCode(@Param("now") LocalDateTime now);
}
