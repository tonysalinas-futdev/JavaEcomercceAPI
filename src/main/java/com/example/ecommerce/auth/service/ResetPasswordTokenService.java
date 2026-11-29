package com.example.ecommerce.auth.service;

import com.example.ecommerce.auth.exceptions.otp.InvalidResetPasswordTokenException;
import com.example.ecommerce.auth.exceptions.otp.ResetPasswordTokenAlreadyConsumedException;
import com.example.ecommerce.auth.exceptions.otp.ResetPasswordTokenExpiredException;
import com.example.ecommerce.auth.exceptions.otp.ResetPasswordTokenNotFoundException;
import com.example.ecommerce.auth.model.ResetPasswordToken;
import com.example.ecommerce.auth.repository.ResetPasswordTokenRepository;
import com.example.ecommerce.auth.utils.ResetTokenGenerator;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Transactional
@Slf4j
@Service
@RequiredArgsConstructor
public class ResetPasswordTokenService {
    private final ResetPasswordTokenRepository repository;

    public ResetPasswordToken create(Long userId){

     String value = ResetTokenGenerator.generate();
     Instant expiresAt = Instant.now().plus(Duration.ofMinutes(5));
     ResetPasswordToken otp = repository.save(ResetPasswordToken.builder()
                     .expiresAt(expiresAt)
                     .userId(userId)
                     .value(value)
                     .invalid(false)
             .build());
     log.info("Reset password token generated for userId={}", userId);
     return otp;

    };

    public ResetPasswordToken verifyAndReturn(String value){
        ResetPasswordToken otp = repository.findByValue(value).orElseThrow((ResetPasswordTokenNotFoundException::new));
        if (Instant.now().isAfter(otp.getExpiresAt())){
            throw new ResetPasswordTokenExpiredException();
        }
        if (otp.getConsumedAt()!=null){
            throw new ResetPasswordTokenAlreadyConsumedException();
        }

        if (otp.isInvalid()){
            throw new InvalidResetPasswordTokenException();
        }
        log.info("OTP with id={} successfully verified", otp.getId());
        return otp;
    }

    public void markAsConsumed(ResetPasswordToken resetPasswordToken){
        resetPasswordToken.setConsumedAt(Instant.now());
        repository.save(resetPasswordToken);
        log.info("Reset Password Token with id={} marked as consumed" ,resetPasswordToken.getId());
    }

    public void markAllUserTokensAsUsed(Long userId){
        List<ResetPasswordToken> tokens = repository.findAllByUserId(userId);
        tokens.forEach(token->{
            if (!token.isInvalid()){
                token.setInvalid(true);
            }
        });
        repository.saveAll(tokens);
    }
}
