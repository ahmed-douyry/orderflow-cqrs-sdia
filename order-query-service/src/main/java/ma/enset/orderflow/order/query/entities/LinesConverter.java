package ma.enset.orderflow.order.query.entities;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.*;
import java.util.List;
import ma.enset.orderflow.api.Domain.OrderLine;

@Converter
public class LinesConverter implements AttributeConverter<List<OrderLine>, String> {
  private static final ObjectMapper MAPPER = new ObjectMapper();

  public String convertToDatabaseColumn(List<OrderLine> lines) {
    try {
      return MAPPER.writeValueAsString(lines);
    } catch (Exception e) {
      throw new IllegalStateException(e);
    }
  }

  public List<OrderLine> convertToEntityAttribute(String json) {
    try {
      return MAPPER.readValue(json, new TypeReference<>() {});
    } catch (Exception e) {
      throw new IllegalStateException(e);
    }
  }
}
