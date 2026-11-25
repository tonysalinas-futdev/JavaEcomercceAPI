package com.example.ecommerce.products.mappers;

import com.example.ecommerce.categories.mappers.CategoryMappers;
import com.example.ecommerce.products.DTOs.request.UpdateProductDTO;
import com.example.ecommerce.products.DTOs.response.ProductAdminDetailsDTO;
import com.example.ecommerce.products.DTOs.request.CreateProductDTO;
import com.example.ecommerce.products.DTOs.response.ProductDetailsDTO;
import com.example.ecommerce.products.DTOs.response.ProductListDTO;
import com.example.ecommerce.products.model.Product;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(
    componentModel = "spring",
    uses = {CategoryMappers.class})
public interface ProductMappers {

  Product createProductDTOToEntity(CreateProductDTO dto);

  ProductDetailsDTO productToDetailsDTO(Product product);

  ProductAdminDetailsDTO productToAdminDetailsDTO(Product product);

  ProductListDTO productToProductListDTO(Product product);

  @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
  Product updateEntity(UpdateProductDTO dto, @MappingTarget Product entity);
}
