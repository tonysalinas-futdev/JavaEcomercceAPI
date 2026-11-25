package com.example.ecommerce.products.utils;

import com.example.ecommerce.products.exceptions.InsufficientStockException;
import com.example.ecommerce.products.exceptions.ProductUnavailableException;
import com.example.ecommerce.products.model.Product;

public class ProductValidator {

  public static void validateAvailabilityAndStock(Product product, Integer quantity) {

    if (!product.getIsAvailable()) {
      throw new ProductUnavailableException(product.getName());
    }

    if (product.getStock() < quantity) {
      throw new InsufficientStockException(
              product.getName());
    }
  }
}
