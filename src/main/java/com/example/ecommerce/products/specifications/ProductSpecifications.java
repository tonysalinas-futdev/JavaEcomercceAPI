package com.example.ecommerce.products.specifications;

import com.example.ecommerce.categories.model.Category;
import com.example.ecommerce.products.model.Product;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;

public class ProductSpecifications {
  public static Specification<Product> hasName(String name) {
    return (root, query, cb) ->
        name == null
            ? cb.conjunction()
            : cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%");
  }

  public static Specification<Product> filterByMinPrice(BigDecimal minPrice) {
    return (root, query, cb) ->
        minPrice == null ? cb.conjunction() : cb.greaterThanOrEqualTo(root.get("price"), minPrice);
  }

  public static Specification<Product> filterByMaxPrice(BigDecimal maxPrice) {
    return (root, query, cb) ->
        maxPrice == null ? cb.conjunction() : cb.lessThanOrEqualTo(root.get("price"), maxPrice);
  }

  public static Specification<Product> filterByCategory(Category category) {
    return (root, query, cb) ->
        category == null ? cb.conjunction() : cb.equal(root.get("category"), category);
  }
}
