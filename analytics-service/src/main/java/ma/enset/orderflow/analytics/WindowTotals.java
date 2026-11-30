package ma.enset.orderflow.analytics;

import java.math.BigDecimal;
import java.util.*;
import ma.enset.orderflow.api.Domain.OrderMetric;

/** IDs conservés pour dédupliquer les reprises d'outbox dans la même fenêtre. */
public class WindowTotals {
  public Map<String, BigDecimal> orders = new LinkedHashMap<>();

  public WindowTotals() {}

  public WindowTotals add(OrderMetric event) {
    WindowTotals next = new WindowTotals();
    next.orders.putAll(orders);
    next.orders.putIfAbsent(event.orderId(), event.total());
    return next;
  }

  @com.fasterxml.jackson.annotation.JsonIgnore
  public long getCount() {
    return orders.size();
  }

  @com.fasterxml.jackson.annotation.JsonIgnore
  public BigDecimal getTotal() {
    return orders.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
  }
}
