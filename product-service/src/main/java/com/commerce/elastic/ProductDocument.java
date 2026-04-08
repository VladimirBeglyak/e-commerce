package com.commerce.elastic;

import java.math.BigDecimal;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

@Data
@Document(indexName = "products")
public class ProductDocument {

  @Id
  private Long id;
  @Field(type = FieldType.Text, analyzer = "russian")
  private String name;
  @Field(type = FieldType.Text, analyzer = "russian")
  private String description;
  private BigDecimal price;
}