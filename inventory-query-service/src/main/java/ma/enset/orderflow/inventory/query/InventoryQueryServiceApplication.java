package ma.enset.orderflow.inventory.query;
        import org.springframework.boot.SpringApplication;
        import org.springframework.boot.autoconfigure.SpringBootApplication;
        @SpringBootApplication

        @org.springframework.context.annotation.Import(ma.enset.orderflow.security.ApiSecurity.class)
        public class InventoryQueryServiceApplication { public static void main(String[] args) { SpringApplication.run(InventoryQueryServiceApplication.class,args); } }
