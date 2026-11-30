package ma.enset.orderflow.order.query.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import ma.enset.orderflow.order.query.entities.OutboxEntry;
import java.util.List;
public interface OutboxRepository extends JpaRepository<OutboxEntry,String> {
    List<OutboxEntry> findTop50BySentFalseOrderByOccurredAtAsc();
}
