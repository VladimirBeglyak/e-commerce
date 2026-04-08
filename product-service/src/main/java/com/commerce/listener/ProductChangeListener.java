package com.commerce.listener;

import com.commerce.elastic.ProductDocument;
import com.commerce.elastic.ProductElasticRepository;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@Component
@RequiredArgsConstructor
@Slf4j
public class ProductChangeListener {

  private final ProductElasticRepository elasticRepository;
  private final JsonMapper jsonMapper;

  @KafkaListener(topics = "dbserver1.public.products", groupId = "product-group")
  public void handleProductChange(String message) {
    try {
      JsonNode root = jsonMapper.readTree(message);
      JsonNode payload = root.get("payload");
      if (payload == null) {
        log.warn("No payload in message");
        return;
      }

      String deleted = payload.has("__deleted") ? payload.get("__deleted").asString() : "false";

      if ("true".equals(deleted)) {
        long id = payload.get("id").asLong();
        elasticRepository.deleteById(id);
        log.info("Deleted product from index {}", id);
      } else {
        ProductDocument doc = new ProductDocument();
        doc.setId(payload.get("id").asLong());
        doc.setName(payload.get("name").asString());
        doc.setDescription(payload.has("description") ? payload.get("description").asString() : null);
        double priceDouble = payload.get("price").asDouble();
        doc.setPrice(BigDecimal.valueOf(priceDouble));
        elasticRepository.save(doc);
        log.info("Indexed product {}", doc.getId());
      }
    } catch (Exception e) {
      log.error("Error processing CDC message", e);
    }
  }
}