package ma.enset.orderflow.order.command;
        import org.springframework.boot.SpringApplication;
        import org.springframework.boot.autoconfigure.SpringBootApplication;
        @SpringBootApplication

        @org.springframework.context.annotation.Import(ma.enset.orderflow.security.ApiSecurity.class)
        public class OrderCommandServiceApplication { public static void main(String[] args) { SpringApplication.run(OrderCommandServiceApplication.class,args); } }
