package ma.enset.orderflow.customer.command;
        import org.springframework.boot.SpringApplication;
        import org.springframework.boot.autoconfigure.SpringBootApplication;
        @SpringBootApplication

        @org.springframework.context.annotation.Import(ma.enset.orderflow.security.ApiSecurity.class)
        public class CustomerCommandServiceApplication { public static void main(String[] args) { SpringApplication.run(CustomerCommandServiceApplication.class,args); } }
