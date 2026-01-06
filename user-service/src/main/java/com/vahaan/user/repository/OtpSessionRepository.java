package com.vahaan.user.repository;

import com.vahaan.user.entity.OtpSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface OtpSessionRepository extends JpaRepository<OtpSession, UUID> {
    Optional<OtpSession> findByAadhaarNumberAndOtpAndIsVerifiedFalse(String aadhaarNumber, String otp);
    
    @Modifying
    @Query("DELETE FROM OtpSession o WHERE o.expiresAt < :now")
    void deleteExpiredOtps(@Param("now") LocalDateTime now);
    
    @Modifying
    @Query("UPDATE OtpSession o SET o.isVerified = true WHERE o.aadhaarNumber = :aadhaarNumber AND o.otp = :otp")
    void markAsVerified(@Param("aadhaarNumber") String aadhaarNumber, @Param("otp") String otp);
}

