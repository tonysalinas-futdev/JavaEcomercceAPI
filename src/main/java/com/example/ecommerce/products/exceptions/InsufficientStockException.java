package com.example.ecommerce.products.exceptions;

import com.example.ecommerce.shared.exceptions.BasicException;

public class InsufficientStockException extends BasicException {
  public InsufficientStockException(String productName) {
    super("Insufficient stock for product " + productName + " try again later");
  }
}
