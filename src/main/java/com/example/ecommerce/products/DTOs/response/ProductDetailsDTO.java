package com.example.ecommerce.products.DTOs.response;

import com.example.ecommerce.categories.categoryDTOs.CategoryListDTO;
import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record ProductDetailsDTO(
    Long id,
    String name,
    String description,
    String pic,
    BigDecimal price,
    Boolean isAvailable,
    CategoryListDTO category) {}
