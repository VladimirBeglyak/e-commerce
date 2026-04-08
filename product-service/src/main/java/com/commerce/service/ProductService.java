package com.commerce.service;

import com.commerce.entity.Product;
import com.commerce.model.ProductResponse;
import com.commerce.repository.ProductRepository;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProductService {

  private final ProductRepository productRepository;

  @CacheEvict(value = "products", key = "#result.id")
  public ProductResponse createProduct(Product product) {
    product.setCreatedAt(LocalDateTime.now());
    product.setUpdatedAt(LocalDateTime.now());
    return toResponse(productRepository.save(product));
  }

  @Cacheable(value = "products", key = "#id")
  public ProductResponse getProduct(Long id) {
    return productRepository.findById(id)
        .map(this::toResponse)
        .orElseThrow(() -> new RuntimeException("Product not found"));
  }

  @CacheEvict(value = "products", key = "#id")
  public ProductResponse updateProduct(Long id, Product updated) {
    Product existing = productRepository.findById(id)
        .orElseThrow(() -> new RuntimeException("Product not found"));
    existing.setName(updated.getName());
    existing.setDescription(updated.getDescription());
    existing.setPrice(updated.getPrice());
    existing.setStock(updated.getStock());
    existing.setUpdatedAt(LocalDateTime.now());
    return toResponse(productRepository.save(existing));
  }

  private ProductResponse toResponse(Product product) {
    return new ProductResponse(
        product.getId(),
        product.getName(),
        product.getDescription(),
        product.getPrice(),
        product.getStock(),
        product.getCreatedAt(),
        product.getUpdatedAt()
    );
  }
}