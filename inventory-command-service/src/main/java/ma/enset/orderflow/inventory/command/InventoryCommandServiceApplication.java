package ma.enset.orderflow.inventory.command;
        import org.springframework.boot.SpringApplication;
        import org.springframework.boot.autoconfigure.SpringBootApplication;
        @SpringBootApplication

        @org.springframework.context.annotation.Import(ma.enset.orderflow.security.ApiSecurity.class)
        public class InventoryCommandServiceApplication { public static void main(String[] args) { SpringApplication.run(InventoryCommandServiceApplication.class,args); } }
