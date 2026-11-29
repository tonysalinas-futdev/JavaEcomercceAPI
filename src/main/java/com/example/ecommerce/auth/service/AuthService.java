package com.example.ecommerce.auth.service;

import com.example.ecommerce.auth.dtos.response.AuthResponseDTO;
import com.example.ecommerce.auth.dtos.request.LoginDTO;
import com.example.ecommerce.auth.dtos.request.ResetPasswordDTO;
import com.example.ecommerce.auth.dtos.request.SignUpDTO;
import com.example.ecommerce.auth.events.ResetPasswordProcessRequestedEvent;
import com.example.ecommerce.auth.exceptions.UserNotFoundForAuthenticationException;
import com.example.ecommerce.auth.exceptions.UserNotFoundForPasswordRecoveryException;
import com.example.ecommerce.auth.model.ResetPasswordToken;
import com.example.ecommerce.auth.model.Token;
import com.example.ecommerce.auth.utils.JwtTokenParser;
import com.example.ecommerce.auth.utils.JwtTokenProvider;
import com.example.ecommerce.auth.utils.ResetTokenGenerator;
import com.example.ecommerce.shared.exceptions.NotFoundException;
import com.example.ecommerce.users.models.User;
import com.example.ecommerce.users.services.UserQueryService;
import com.example.ecommerce.users.services.UserService;
import io.jsonwebtoken.Claims;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.Optional;

@Transactional
@Service
@Validated
@RequiredArgsConstructor
@Slf4j
public class AuthService {
  private final UserQueryService userQueryService;
  private final UserService userService;
  private final AuthenticationManager authenticationManager;
  private final TokenService tokenService;
  private final JwtTokenProvider jwtTokenProvider;
  private final JwtTokenParser parser;
  private final TokenValidationService validationService;
  private final ResetPasswordTokenService otpService;
    private final ApplicationEventPublisher publisher;




  @Transactional
  public AuthResponseDTO login(@Valid LoginDTO dto) {
    authenticationManager.authenticate(
        new UsernamePasswordAuthenticationToken(dto.email(), dto.password()));
    User user = new User();
    try {
        user = userQueryService.findByEmailOrThrow(dto.email());

    }catch (NotFoundException ex){
        log.info("User with email={} not found", dto.email());
        throw new UserNotFoundForAuthenticationException();
    }
    String accessToken = jwtTokenProvider.createAccessToken(user);
    String refreshToken = jwtTokenProvider.createRefreshToken(user);
    tokenService.saveUserTokenAndDeletePrevious(user, refreshToken);

    log.atInfo()
        .addKeyValue("event_type", "user_authenticated")
        .addKeyValue("user_id", user.getId())
        .addKeyValue("user_email", user.getEmail())
        .log("User authenticated successfully");

    return new AuthResponseDTO(accessToken, refreshToken);
  }

  @Transactional
  public AuthResponseDTO signUp(@Valid SignUpDTO dto) {
    User user = userService.registerUser(dto);
    String accessToken = jwtTokenProvider.createAccessToken(user);
    String refreshToken = jwtTokenProvider.createRefreshToken(user);
    tokenService.saveUserTokenAndDeletePrevious(user, refreshToken);
    log.atInfo()
        .addKeyValue("event_type", "user_signed_up")
        .addKeyValue("user_id", user.getId())
        .addKeyValue("user_email", user.getEmail())
        .log("User registered and authenticated successfully");

    return new AuthResponseDTO(accessToken, refreshToken);
  }

  public AuthResponseDTO refreshToken(String tokenValue) {
    Token token = tokenService.getByValue(tokenValue);

    validationService.validateRefreshToken(token);
    Claims payload = parser.parse(token.getValue());
    User user = userQueryService.findByEmailOrThrow(payload.getSubject());

    String accessToken = jwtTokenProvider.createAccessToken(user);
    String refreshToken = jwtTokenProvider.createRefreshToken(user);
    tokenService.saveUserTokenAndDeletePrevious(user, refreshToken);

    log.atInfo()
        .addKeyValue("event_type", "token_refreshed")
        .addKeyValue("user_id", user.getId())
        .addKeyValue("user_email", user.getEmail())
        .log("Authentication tokens refreshed successfully");

    return new AuthResponseDTO(accessToken, refreshToken);
  }


  public void logout(Authentication authentication){

        User  user = userQueryService.findByEmailOrThrow(authentication.getName());


      Optional<Token> validToken = user.getTokens().stream().filter(token->!token.isRevoked()).findFirst();
      if (validToken.isPresent()){
          tokenService.revokeToken(validToken.get());

          log.atInfo()
                  .addKeyValue("event_type", "logout")
                  .addKeyValue("user_id", user.getId())
                  .addKeyValue("user_email", user.getEmail())
                  .log("Token revoke successfully");
      }
  }

  public ResetPasswordToken claimPasswordResetToken(String email){
      User user = new User();
      try{
          user = userQueryService.findByEmailOrThrow(email);

      } catch (NotFoundException e) {
          log.info("User with email={} not found", email);
          throw new UserNotFoundForPasswordRecoveryException();
      }

      String resetTokenValue = ResetTokenGenerator.generate();
      otpService.markAllUserTokensAsUsed(user.getId());
      ResetPasswordToken token =otpService.create(user.getId());
      log.info("The userId={} has claim a OTP", user.getId());
      publisher.publishEvent(new ResetPasswordProcessRequestedEvent(email, resetTokenValue));
        return token;
  }

  public void verifyResetPasswordTokenAndChangePassword(ResetPasswordDTO dto, String token){
      ResetPasswordToken verifiedToken = otpService.verifyAndReturn(token);
      userService.resetPassword(dto.password(),verifiedToken.getUserId());
      otpService.markAsConsumed(verifiedToken);
      log.info("Successfully verified reset password token and change password for userId={}", verifiedToken.getUserId());
  }
}
