package ma.enset.orderflow.order.query.repositories;
import org.springframework.data.jpa.repository.JpaRepository;
        import ma.enset.orderflow.order.query.entities.PurchaseOrder;
        public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder,String> {}
