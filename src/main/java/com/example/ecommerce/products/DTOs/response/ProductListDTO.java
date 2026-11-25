package com.example.ecommerce.products.DTOs.response;

import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record ProductListDTO(String name, BigDecimal price, String description, String pic) {}
