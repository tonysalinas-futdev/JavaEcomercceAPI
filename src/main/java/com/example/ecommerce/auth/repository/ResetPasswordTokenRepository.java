package com.example.ecommerce.auth.repository;

import com.example.ecommerce.auth.model.ResetPasswordToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ResetPasswordTokenRepository extends JpaRepository<ResetPasswordToken, UUID> {

    Optional<ResetPasswordToken> findByValue(String value);
    Optional<ResetPasswordToken> findByUserId(Long userId);
    List<ResetPasswordToken> findAllByUserId(Long userId);
}
