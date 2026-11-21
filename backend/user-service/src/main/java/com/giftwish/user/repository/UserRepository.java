package com.giftwish.user.repository;

import com.giftwish.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for User entity operations.
 */
@Repository
public interface UserRepository extends JpaRepository<User, UUID> {
    
    // ===== Find Operations =====
    
    Optional<User> findByEmail(String email);
    
    Optional<User> findByPhone(String phone);
    
    Optional<User> findByEmailVerificationToken(String token);
    
    Optional<User> findByPasswordResetToken(String token);
    
    // ===== Existence Checks =====
    
    boolean existsByEmail(String email);
    
    boolean existsByPhone(String phone);
    
    // ===== Update Operations =====
    
    @Modifying
    @Query("UPDATE User u SET u.lastLoginAt = :loginTime WHERE u.id = :userId")
    void updateLastLoginTime(@Param("userId") UUID userId, @Param("loginTime") LocalDateTime loginTime);
    
    @Modifying
    @Query("UPDATE User u SET u.emailVerified = true, u.emailVerificationToken = null, u.emailVerificationExpiry = null WHERE u.id = :userId")
    void verifyEmail(@Param("userId") UUID userId);
    
    @Modifying
    @Query("UPDATE User u SET u.password = :password, u.passwordResetToken = null, u.passwordResetExpiry = null WHERE u.id = :userId")
    void updatePassword(@Param("userId") UUID userId, @Param("password") String password);
    
    @Modifying
    @Query("UPDATE User u SET u.status = :status WHERE u.id = :userId")
    void updateStatus(@Param("userId") UUID userId, @Param("status") User.UserStatus status);
}
