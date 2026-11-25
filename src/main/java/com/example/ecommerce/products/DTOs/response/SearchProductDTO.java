package com.example.ecommerce.products.DTOs.response;

import com.example.ecommerce.products.utils.ProductSortCriteria;
import com.example.ecommerce.shared.utils.PaginationCriteria;
import jakarta.validation.constraints.AssertTrue;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SearchProductDTO {
  private String name;

  private BigDecimal minPrice;

  private BigDecimal maxPrice;

  @AssertTrue(message = "The max price must be bigger than the min price")
  public Boolean validatePrices() {
    if (minPrice == null || maxPrice == null) {
      return true;
    }
    return minPrice.compareTo(maxPrice) == -1;
  }

  private Long categoryId;

  PaginationCriteria<ProductSortCriteria> paginationCriteria;
}
