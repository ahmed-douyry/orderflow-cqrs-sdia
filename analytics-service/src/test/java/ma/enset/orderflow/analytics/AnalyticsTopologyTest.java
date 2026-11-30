package ma.enset.orderflow.analytics;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.*;
import ma.enset.orderflow.api.Domain.OrderMetric;
import org.apache.kafka.common.serialization.*;
import org.apache.kafka.streams.*;
import org.apache.kafka.streams.state.WindowStore;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.support.serializer.JsonSerde;

class AnalyticsTopologyTest {
  @Test
  void fiveSecondWindowsAndOutboxDeduplication() {
    StreamsBuilder builder = new StreamsBuilder();
    AnalyticsTopology.build(builder);
    Properties config = new Properties();
    config.put(StreamsConfig.APPLICATION_ID_CONFIG, "analytics-test");
    config.put(StreamsConfig.BOOTSTRAP_SERVERS_CONFIG, "dummy:9092");
    try (TopologyTestDriver driver = new TopologyTestDriver(builder.build(), config)) {
      var topic =
          driver.createInputTopic(
              "orders.created",
              new StringSerializer(),
              new JsonSerde<>(OrderMetric.class).serializer());
      topic.pipeInput("a", new OrderMetric("a", 1000, new BigDecimal("100.50")), 1000L);
      topic.pipeInput("a", new OrderMetric("a", 1000, new BigDecimal("100.50")), 1100L);
      topic.pipeInput("b", new OrderMetric("b", 4999, new BigDecimal("20.00")), 4999L);
      topic.pipeInput("c", new OrderMetric("c", 5000, new BigDecimal("9.00")), 5000L);
      WindowStore<String, WindowTotals> store = driver.getWindowStore(AnalyticsTopology.STORE);
      assertEquals(2, store.fetch("ALL", 0).getCount());
      assertEquals(0, new BigDecimal("120.50").compareTo(store.fetch("ALL", 0).getTotal()));
      assertEquals(1, store.fetch("ALL", 5000).getCount());
    }
  }
}
