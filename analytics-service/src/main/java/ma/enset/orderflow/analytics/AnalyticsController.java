package ma.enset.orderflow.analytics;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import org.apache.kafka.streams.*;
import org.apache.kafka.streams.state.*;
import org.springframework.kafka.config.StreamsBuilderFactoryBean;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {
  private final StreamsBuilderFactoryBean factory;

  public AnalyticsController(StreamsBuilderFactoryBean factory) {
    this.factory = factory;
  }

  public record WindowView(long start, long end, long count, BigDecimal total) {}

  @GetMapping("/windows")
  public List<WindowView> windows() {
    KafkaStreams streams = factory.getKafkaStreams();
    if (streams == null || streams.state() != KafkaStreams.State.RUNNING)
      throw new IllegalStateException("Kafka Streams démarre");
    ReadOnlyWindowStore<String, WindowTotals> store =
        streams.store(
            StoreQueryParameters.fromNameAndType(
                AnalyticsTopology.STORE, QueryableStoreTypes.windowStore()));
    List<WindowView> result = new ArrayList<>();
    try (WindowStoreIterator<WindowTotals> rows =
        store.fetch("ALL", Instant.now().minusSeconds(3600), Instant.now())) {
      while (rows.hasNext()) {
        var row = rows.next();
        result.add(
            new WindowView(row.key, row.key + 5000, row.value.getCount(), row.value.getTotal()));
      }
    }
    result.sort(Comparator.comparingLong(WindowView::start).reversed());
    return result.stream().limit(60).toList();
  }
}
