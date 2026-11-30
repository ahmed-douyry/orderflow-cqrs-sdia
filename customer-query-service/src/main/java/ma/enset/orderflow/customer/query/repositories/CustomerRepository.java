package ma.enset.orderflow.customer.query.repositories;

import ma.enset.orderflow.customer.query.entities.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, String> {}
