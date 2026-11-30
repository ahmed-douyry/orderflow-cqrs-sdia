package ma.enset.orderflow.order.query.repositories;

import java.util.List;
import ma.enset.orderflow.order.query.entities.OutboxEntry;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OutboxRepository extends JpaRepository<OutboxEntry, String> {
  List<OutboxEntry> findTop50BySentFalseOrderByOccurredAtAsc();
}
