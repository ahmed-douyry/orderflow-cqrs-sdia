package ma.enset.orderflow.order.query.repositories;

import ma.enset.orderflow.order.query.entities.PurchaseOrder;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, String> {}
