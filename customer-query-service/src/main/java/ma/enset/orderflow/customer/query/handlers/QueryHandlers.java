package ma.enset.orderflow.customer.query.handlers;
import org.springframework.stereotype.Component;
    import org.springframework.transaction.annotation.Transactional;
    import ma.enset.orderflow.api.Domain.*;
    import ma.enset.orderflow.customer.query.repositories.*;
    import ma.enset.orderflow.customer.query.entities.*;
    @Component @Transactional(readOnly=true)
    public class QueryHandlers { private final CustomerRepository customers; public QueryHandlers(CustomerRepository customers) { this.customers=customers; } @org.axonframework.queryhandling.QueryHandler public java.util.List<CustomerView> all(AllCustomers q) { return customers.findAll(org.springframework.data.domain.Sort.by("id")).stream().map(Customer::view).toList(); }
@org.axonframework.queryhandling.QueryHandler public CustomerView one(CustomerById q) { return customers.findById(q.id()).map(Customer::view).orElse(null); } }
