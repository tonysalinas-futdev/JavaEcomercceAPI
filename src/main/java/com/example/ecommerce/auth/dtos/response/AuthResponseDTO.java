package com.example.ecommerce.auth.dtos.response;

import lombok.Builder;

@Builder
public record AuthResponseDTO(String accessToken, String refreshToken) {}
