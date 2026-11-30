package ma.enset.orderflow.inventory.query.entities;
import jakarta.persistence.*;
        import ma.enset.orderflow.api.Domain.*;
        import java.math.BigDecimal;
        import java.time.*;
        import java.util.List;
        @Entity @Table(name="inventory_product")
        public class Product {
            @Id public String id;
    public String name;
    public String categoryId;
    @Column(precision=18,scale=2) public BigDecimal price;
    public int stock;
    @Enumerated(EnumType.STRING) public ProductState state;
        public Product() {}
        public ProductView view() { return new ProductView(id,name,categoryId,price,stock,state); }
        }
