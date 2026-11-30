package ma.enset.orderflow.customer.query.repositories;
import org.springframework.data.jpa.repository.JpaRepository;
        import ma.enset.orderflow.customer.query.entities.Customer;
        public interface CustomerRepository extends JpaRepository<Customer,String> {}
