package com.example.ecommerce.products.DTOs.response;

import com.example.ecommerce.categories.categoryDTOs.CategoryListDTO;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProductAdminDetailsDTO(
    Long id,
    String name,
    String description,
    String pic,
    BigDecimal price,
    CategoryListDTO category,
    Boolean isAvailable,
    LocalDateTime createdAt,
    LocalDateTime updatedAt,
    Integer stock) {}
