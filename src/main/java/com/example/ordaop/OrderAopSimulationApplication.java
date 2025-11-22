package com.example.ordaop;

import com.example.ordaop.orders.Order;
import com.example.ordaop.service.OrderService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.context.ConfigurableApplicationContext;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

@SpringBootApplication(scanBasePackages = "com.example.ordaop")
@EnableAsync
public class OrderAopSimulationApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrderAopSimulationApplication.class, args);
    }

    @Bean
    public CommandLineRunner run(OrderService orderService, ConfigurableApplicationContext ctx) {
        return args -> {
            System.out.println("=== INICIO DE SIMULACIÓN DE PEDIDOS ===");

            List<Order> orders = List.of(
                    new Order(1, 34.5, "Ana López"),
                    new Order(2, 59.0, "Carlos Gómez"),
                    new Order(3, 19.9, "Marta Ruiz"),
                    new Order(4, 120.0, "Diego Torres"),
                    new Order(5, 9.99, "Laura Fernández"),
                    new Order(6, 45.0, "Pedro Ramírez"),
                    new Order(7, 29.99, "Sofía Medina"),
                    new Order(8, 75.5, "Juan Pérez"),
                    new Order(9, 12.0, "Lucía Vargas"),
                    new Order(10, 240.0, "Jorge Castillo")
            );

            orders.forEach(o -> System.out.println("[INFO] Pedido " + o.getId() + " recibido para el cliente: " + o.getCustomerName()));

            CompletableFuture<?>[] futures = orders.stream()
                    .map(orderService::processOrderAsync)
                    .toArray(CompletableFuture[]::new);

            try {
                CompletableFuture.allOf(futures).join();
            } catch (CompletionException ex) {
                // Al menos uno falló; ya fue auditado por el aspecto. No re-lanzamos para permitir finalizar.
            }

            System.out.println("=== PROCESAMIENTO FINALIZADO ===");

            int code = SpringApplication.exit(ctx, () -> 0);
            System.exit(code);
        };
    }
}
