package ma.enset.orderflow.api;

import java.math.BigDecimal;

public final class Rules {
  private Rules() {}

  public static void require(boolean condition, String message) {
    if (!condition) throw new IllegalArgumentException(message);
  }

  public static void text(String value, String name) {
    require(value != null && !value.isBlank(), name + " obligatoire");
  }

  public static void positive(BigDecimal value, String name) {
    require(value != null && value.signum() > 0, name + " doit être positif");
  }
}
