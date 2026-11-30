package ma.enset.orderflow.customer.query.entities;
import jakarta.persistence.*;
        import ma.enset.orderflow.api.Domain.*;
        import java.math.BigDecimal;
        import java.time.*;
        import java.util.List;
        @Entity @Table(name="customer_customer")
        public class Customer {
            @Id public String id;
    public String name;
    @Column(length=1000) public String address;
    public String email;
    public String phone;
        public Customer() {}
        public CustomerView view() { return new CustomerView(id,name,address,email,phone); }
        }
