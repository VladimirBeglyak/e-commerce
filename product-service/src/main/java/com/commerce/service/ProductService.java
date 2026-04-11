package com.commerce.service;

import com.commerce.entity.Product;
import com.commerce.model.ProductCreateRequest;
import com.commerce.model.ProductResponse;
import com.commerce.model.ProductUpdateRequest;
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
  public ProductResponse createProduct(ProductCreateRequest productCreateRequest) {
    Product product = new Product();
    product.setName(productCreateRequest.name());
    product.setPrice(productCreateRequest.price());
    product.setDescription(productCreateRequest.description());
    product.setStock(productCreateRequest.stock());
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
  public ProductResponse updateProduct(Long id, ProductUpdateRequest productUpdateRequest) {
    Product existing = productRepository.findById(id)
        .orElseThrow(() -> new RuntimeException("Product not found"));
    existing.setName(productUpdateRequest.name());
    existing.setDescription(productUpdateRequest.description());
    existing.setPrice(productUpdateRequest.price());
    existing.setStock(productUpdateRequest.stock());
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