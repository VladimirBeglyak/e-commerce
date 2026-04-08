package com.commerce.config;

import com.commerce.model.ProductResponse;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.data.redis.serializer.SerializationException;
import tools.jackson.databind.json.JsonMapper;

public class CustomJackson3JsonRedisSerializer implements RedisSerializer<ProductResponse> {

  private final JsonMapper jsonMapper;

  public CustomJackson3JsonRedisSerializer() {
    this.jsonMapper = JsonMapper.builder()
        .findAndAddModules()
        .build();
  }

  @Override
  public byte[] serialize(ProductResponse object) throws SerializationException {
    try {
      return jsonMapper.writeValueAsBytes(object);
    } catch (Exception e) {
      throw new SerializationException("Could not serialize object: " + e.getMessage(), e);
    }
  }

  @Override
  public ProductResponse deserialize(byte[] bytes) throws SerializationException {
    if (bytes == null) {
      return null;
    }
    try {
      return jsonMapper.readValue(bytes, ProductResponse.class);
    } catch (Exception e) {
      throw new SerializationException("Could not deserialize object: " + e.getMessage(), e);
    }
  }
}