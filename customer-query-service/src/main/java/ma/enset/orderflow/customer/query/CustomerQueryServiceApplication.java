package ma.enset.orderflow.customer.query;
        import org.springframework.boot.SpringApplication;
        import org.springframework.boot.autoconfigure.SpringBootApplication;
        @SpringBootApplication

        @org.springframework.context.annotation.Import(ma.enset.orderflow.security.ApiSecurity.class)
        public class CustomerQueryServiceApplication { public static void main(String[] args) { SpringApplication.run(CustomerQueryServiceApplication.class,args); } }
