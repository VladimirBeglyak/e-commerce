package com.commerce.elastic;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

public interface ProductElasticRepository extends ElasticsearchRepository<ProductDocument, Long> {

  List<ProductDocument> findByName(String name);

  // Поиск по имени, содержащему подстроку (без анализатора, для простого поиска)
  List<ProductDocument> findByNameContaining(String namePart);

  // Поиск по описанию (с использованием анализатора)
  List<ProductDocument> findByDescription(String description);

  // Комбинированный поиск
  List<ProductDocument> findByNameAndPrice(String name, BigDecimal price);

  // Поиск товаров дешевле заданной цены (с сортировкой)
  List<ProductDocument> findByPriceLessThanOrderByPriceDesc(BigDecimal price);

  // Поиск по регулярному выражению в названии
  List<ProductDocument> findByNameRegex(String regex);
}