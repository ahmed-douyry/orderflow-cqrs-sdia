package ma.enset.orderflow.customer.query.entities;

import jakarta.persistence.*;
import java.time.*;
import ma.enset.orderflow.api.Domain.*;

@Entity
@Table(name = "customer_customer")
public class Customer {
  @Id public String id;
  public String name;

  @Column(length = 1000)
  public String address;

  public String email;
  public String phone;

  public Customer() {}

  public CustomerView view() {
    return new CustomerView(id, name, address, email, phone);
  }
}
