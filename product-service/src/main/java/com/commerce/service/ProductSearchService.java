package com.commerce.service;

import com.commerce.elastic.ProductDocument;
import com.commerce.elastic.ProductElasticRepository;
import com.commerce.model.ProductSearchResponse;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProductSearchService {

  private final ProductElasticRepository elasticRepository;

  // ---- Базовые операции ----

  public ProductSearchResponse indexProduct(ProductDocument product) {
    return toResponse(elasticRepository.save(product));
  }

  public Optional<ProductSearchResponse> findById(Long id) {
    return elasticRepository.findById(id)
        .map(this::toResponse);
  }

  public void deleteProduct(Long id) {
    elasticRepository.deleteById(id);
  }

  public Iterable<ProductSearchResponse> findAll() {
    List<ProductSearchResponse> products = new ArrayList<>();
    elasticRepository.findAll().forEach(productDocument -> {
      toResponse(productDocument);
      products.add(toResponse(productDocument));
    });
    return products;
  }

  // ---- Поиск ----

  public List<ProductSearchResponse> searchByName(String name) {
    List<ProductSearchResponse> products = new ArrayList<>();
    elasticRepository.findByName(name).forEach(productDocument -> {
      toResponse(productDocument);
      products.add(toResponse(productDocument));
    });
    return products;
  }

  public List<ProductSearchResponse> searchByNameContaining(String part) {
    List<ProductSearchResponse> products = new ArrayList<>();
    elasticRepository.findByNameContaining(part).forEach(productDocument -> {
      toResponse(productDocument);
      products.add(toResponse(productDocument));
    });
    return products;
  }

  public List<ProductSearchResponse> searchByDescription(String description) {
    List<ProductSearchResponse> products = new ArrayList<>();
    elasticRepository.findByDescription(description).forEach(productDocument -> {
      toResponse(productDocument);
      products.add(toResponse(productDocument));
    });
    return products;
  }

  public List<ProductSearchResponse> searchByPriceLessThan(BigDecimal maxPrice) {
    List<ProductSearchResponse> products = new ArrayList<>();
    elasticRepository.findByPriceLessThanOrderByPriceDesc(maxPrice).forEach(productDocument -> {
      toResponse(productDocument);
      products.add(toResponse(productDocument));
    });
    return products;
  }

  private ProductSearchResponse toResponse(ProductDocument productDocument) {
    return new ProductSearchResponse(
        productDocument.getId(),
        productDocument.getName(),
        productDocument.getDescription(),
        productDocument.getPrice()
    );
  }
}