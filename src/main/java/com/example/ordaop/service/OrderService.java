package com.example.ordaop.service;

import com.example.ordaop.annotations.Auditable;
import com.example.ordaop.orders.Order;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class OrderService {

    @Async
    @Auditable
    public CompletableFuture<Void> processOrderAsync(Order order) {
        // Simulate steps: verify stock, charge payment, prepare shipment
        try {
            simulateStep("Verificando stock", 200, 1000);
            // randomly fail on stock check (~10%)
            if (ThreadLocalRandom.current().nextInt(10) < 1) {
                throw new RuntimeException("Error al verificar stock (Error simulado)");
            }

            simulateStep("Procesando pago", 300, 1200);
            // randomly fail on payment (~10%)
            if (ThreadLocalRandom.current().nextInt(10) < 1) {
                throw new RuntimeException("Pago rechazado (Error simulado)");
            }

            simulateStep("Preparando envío", 200, 1500);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Interrumpido durante el procesamiento");
        }
        return CompletableFuture.completedFuture(null);
    }

    private void simulateStep(String name, int minMs, int maxMs) throws InterruptedException {
        int sleep = ThreadLocalRandom.current().nextInt(minMs, maxMs);
        Thread.sleep(sleep);
    }
}
