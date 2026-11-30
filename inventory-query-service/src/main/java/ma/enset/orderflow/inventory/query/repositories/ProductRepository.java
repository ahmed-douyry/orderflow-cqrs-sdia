package ma.enset.orderflow.inventory.query.repositories;

import ma.enset.orderflow.inventory.query.entities.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, String> {}
