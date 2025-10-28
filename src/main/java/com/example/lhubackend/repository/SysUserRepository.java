package com.example.lhubackend.repository;

import com.example.lhubackend.entity.SysUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 系統用戶數據訪問接口
 */
@Repository
public interface SysUserRepository extends JpaRepository<SysUser, Long> {

    /**
     * 根據用戶帳號查詢用戶
     */
    Optional<SysUser> findByUserAccount(String userAccount);

    /**
     * 根據用戶名稱查詢用戶
     */
    List<SysUser> findByUserName(String userName);

    /**
     * 根據暱稱查詢用戶
     */
    List<SysUser> findByNickName(String nickName);

    /**
     * 根據郵箱查詢用戶
     */
    Optional<SysUser> findByEmail(String email);

    /**
     * 根據用戶狀態查詢用戶
     */
    List<SysUser> findByUserStatus(Byte userStatus);

    /**
     * 根據用戶名稱或暱稱模糊查詢
     */
    @Query("SELECT u FROM SysUser u WHERE u.userName LIKE %:searchTerm% OR u.nickName LIKE %:searchTerm%")
    List<SysUser> findByUserNameOrNickNameContaining(@Param("searchTerm") String searchTerm);

    /**
     * 查詢正常狀態的用戶
     */
    @Query("SELECT u FROM SysUser u WHERE u.userStatus = 0")
    List<SysUser> findActiveUsers();

    /**
     * 根據用戶帳號列表查詢用戶
     */
    @Query("SELECT u FROM SysUser u WHERE u.userAccount IN :userAccounts")
    List<SysUser> findByUserAccountIn(@Param("userAccounts") List<String> userAccounts);

    /**
     * 檢查用戶帳號是否存在
     */
    boolean existsByUserAccount(String userAccount);

    /**
     * 檢查郵箱是否存在
     */
    boolean existsByEmail(String email);
}
