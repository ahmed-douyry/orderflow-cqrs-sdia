package ma.enset.orderflow.inventory.query.repositories;
import org.springframework.data.jpa.repository.JpaRepository;
        import ma.enset.orderflow.inventory.query.entities.Category;
        public interface CategoryRepository extends JpaRepository<Category,String> {}
