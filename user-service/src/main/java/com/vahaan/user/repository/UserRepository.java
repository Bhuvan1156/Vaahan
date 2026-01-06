package com.vahaan.user.repository;

import com.vahaan.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByAadhaarNumber(String aadhaarNumber);
    Optional<User> findByMobileNumber(String mobileNumber);
    boolean existsByAadhaarNumber(String aadhaarNumber);
}

