package com.commerce.controller;

import com.commerce.elastic.ProductDocument;
import com.commerce.model.ProductSearchResponse;
import com.commerce.service.ProductSearchService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products/search")
@RequiredArgsConstructor
public class ProductSearchController {

  private final ProductSearchService searchService;

  @GetMapping("/by-name")
  public List<ProductSearchResponse> searchByName(@RequestParam String name) {
    return searchService.searchByName(name);
  }

  @GetMapping("/by-name-part")
  public List<ProductSearchResponse> searchByNameContaining(@RequestParam String part) {
    return searchService.searchByNameContaining(part);
  }

  @PostMapping("/index")
  public ProductSearchResponse index(@RequestBody ProductDocument product) {
    return searchService.indexProduct(product);
  }
}