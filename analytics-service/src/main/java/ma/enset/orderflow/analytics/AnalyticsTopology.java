package ma.enset.orderflow.analytics;

import java.time.Duration;
import ma.enset.orderflow.api.Domain.OrderMetric;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.*;
import org.apache.kafka.streams.kstream.*;
import org.apache.kafka.streams.state.*;
import org.springframework.context.annotation.*;
import org.springframework.kafka.annotation.EnableKafkaStreams;
import org.springframework.kafka.support.serializer.JsonSerde;

@Configuration
@EnableKafkaStreams
public class AnalyticsTopology {
  public static final String STORE = "order-windows";

  @Bean
  public org.apache.kafka.clients.admin.NewTopic orderEvents() {
    return org.springframework.kafka.config.TopicBuilder.name("orders.created")
        .partitions(1)
        .replicas(1)
        .build();
  }

  @Bean
  public KTable<Windowed<String>, WindowTotals> windows(StreamsBuilder builder) {
    return build(builder);
  }

  public static KTable<Windowed<String>, WindowTotals> build(StreamsBuilder builder) {
    JsonSerde<OrderMetric> events = new JsonSerde<>(OrderMetric.class);
    events.ignoreTypeHeaders();
    JsonSerde<WindowTotals> totals = new JsonSerde<>(WindowTotals.class);
    totals.ignoreTypeHeaders();
    return builder.stream(
            "orders.created",
            Consumed.with(Serdes.String(), events)
                .withTimestampExtractor(
                    (record, partitionTime) -> ((OrderMetric) record.value()).timestamp()))
        .groupBy((id, event) -> "ALL", Grouped.with(Serdes.String(), events))
        .windowedBy(TimeWindows.ofSizeAndGrace(Duration.ofSeconds(5), Duration.ofSeconds(10)))
        .aggregate(
            WindowTotals::new,
            (key, event, total) -> total.add(event),
            Materialized
                .<String, WindowTotals, WindowStore<org.apache.kafka.common.utils.Bytes, byte[]>>as(
                    STORE)
                .withKeySerde(Serdes.String())
                .withValueSerde(totals)
                .withRetention(Duration.ofHours(1)));
  }
}
