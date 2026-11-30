package ma.enset.orderflow.order.query.handlers;

import java.util.concurrent.TimeUnit;
import ma.enset.orderflow.api.Domain.OrderMetric;
import ma.enset.orderflow.order.query.repositories.OutboxRepository;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.*;
import org.springframework.stereotype.Component;

@Component
@EnableScheduling
public class OutboxPublisher {
  private final OutboxRepository repo;
  private final KafkaTemplate<String, Object> kafka;
  private static final org.slf4j.Logger LOG =
      org.slf4j.LoggerFactory.getLogger(OutboxPublisher.class);

  public OutboxPublisher(OutboxRepository repo, KafkaTemplate<String, Object> kafka) {
    this.repo = repo;
    this.kafka = kafka;
  }

  @Scheduled(fixedDelay = 1000)
  public void publish() {
    for (var e : repo.findTop50BySentFalseOrderByOccurredAtAsc()) {
      try {
        kafka
            .send("orders.created", e.id, new OrderMetric(e.id, e.occurredAt, e.total))
            .get(10, TimeUnit.SECONDS);
        e.sent = true;
        repo.save(e);
      } catch (Exception failure) {
        LOG.warn("Outbox conservée pour une nouvelle tentative: {}", e.id);
        break;
      }
    }
  }
}
