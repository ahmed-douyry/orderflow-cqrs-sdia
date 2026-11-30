package ma.enset.orderflow.inventory.query.repositories;
import org.springframework.data.jpa.repository.JpaRepository;
        import ma.enset.orderflow.inventory.query.entities.Product;
        public interface ProductRepository extends JpaRepository<Product,String> {}
