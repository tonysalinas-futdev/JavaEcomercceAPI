package com.example.ecommerce.auth.controllers;

import com.example.ecommerce.auth.dtos.request.ResetPasswordDTO;
import com.example.ecommerce.auth.dtos.response.AuthResponseDTO;
import com.example.ecommerce.auth.dtos.request.LoginDTO;
import com.example.ecommerce.auth.dtos.request.SignUpDTO;
import com.example.ecommerce.auth.service.AuthService;
import com.example.ecommerce.auth.utils.CookieManager;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthControllers {
  private final AuthService service;
  private final CookieManager cookieManager;

  @ResponseStatus(HttpStatus.OK)
  @Operation(summary = "Endpoint for sign up", description = "Endpoint for sign up")
  @PostMapping("/sign_up")
  public ResponseEntity<Void> signUp(@RequestBody SignUpDTO dto) {
    AuthResponseDTO tokens = service.signUp(dto);
    ResponseCookie accessCookie = cookieManager.buildAccessTokenCookie(tokens);
    ResponseCookie refreshCookie = cookieManager.buildRefreshTokenCookie(tokens);

    return ResponseEntity.ok()
        .header(HttpHeaders.SET_COOKIE, accessCookie.toString())
        .header(HttpHeaders.SET_COOKIE, refreshCookie.toString())
        .build();
  }

  @ResponseStatus(HttpStatus.OK)
  @Operation(summary = "Endpoint for login", description = "Endpoint for login")
  @PostMapping("/login")
  public ResponseEntity<Void> login(@RequestBody LoginDTO dto) {
    AuthResponseDTO tokens = service.login(dto);
    ResponseCookie accessCookie = cookieManager.buildAccessTokenCookie(tokens);
    ResponseCookie refreshCookie = cookieManager.buildRefreshTokenCookie(tokens);

    return ResponseEntity.ok()
        .header(HttpHeaders.SET_COOKIE, accessCookie.toString())
        .header(HttpHeaders.SET_COOKIE, refreshCookie.toString())
        .build();
  }


    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Endpoint for logout", description = "Endpoint for logout")
    @PostMapping("/logout")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> logout(Authentication authentication){
      service.logout(authentication);
      cookieManager.deleteAccessTokenCookie();
      cookieManager.deleteRefreshTokenCookie();
      return ResponseEntity.ok().build();
    }

    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Endpoint for request a password change", description = "Endpoint for request a password change")
    @PostMapping("/forgot-password")
    public ResponseEntity<Void> requestResetPasswordToken(String email){
      service.claimPasswordResetToken(email);
      return ResponseEntity.ok().build();

    }

    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Endpoint for reset a password", description = "Endpoint for reset a password ")
    @PostMapping("/reset-password/{token}")
    public ResponseEntity<Void> verifyTokenAndChangePassword(@RequestBody ResetPasswordDTO resetPasswordDTO,@PathVariable String token){
        service.verifyResetPasswordTokenAndChangePassword(resetPasswordDTO,token);
        return ResponseEntity.ok().build();

    }



  @ResponseStatus(HttpStatus.OK)
  @Operation(summary = "Endpoint for refresh token", description = "Endpoint for refresh token")
  @PostMapping("/refresh")
  public ResponseEntity<Void> refreshToken(
      @CookieValue(value = "refresh_token") String refreshToken) {
    AuthResponseDTO authResponseDTO = service.refreshToken(refreshToken);
    ResponseCookie accessCookie = cookieManager.buildAccessTokenCookie(authResponseDTO);
    ResponseCookie refreshCookie = cookieManager.buildRefreshTokenCookie(authResponseDTO);

    return ResponseEntity.ok()
        .header(HttpHeaders.SET_COOKIE, accessCookie.toString())
        .header(HttpHeaders.SET_COOKIE, refreshCookie.toString())
        .build();
  }
}
