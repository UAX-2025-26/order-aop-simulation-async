package com.example.ordaop.aspects;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;

@Aspect
@Component
public class AuditAspect {

    private final AtomicInteger successCount = new AtomicInteger(0);
    private final AtomicInteger errorCount = new AtomicInteger(0);

    @Pointcut("@annotation(com.example.ordaop.annotations.Auditable)")
    public void auditableMethods() {}

    @Around("auditableMethods()")
    public Object aroundAuditable(ProceedingJoinPoint pjp) throws Throwable {
        Object[] args = pjp.getArgs();
        String idStr = getOrderId(args);
        System.out.println("--- Auditoría: Inicio de proceso para " + idStr + " ---");
        long start = System.currentTimeMillis();
        try {
            Object result = pjp.proceed();
            if (result instanceof CompletableFuture) {
                CompletableFuture<?> cf = (CompletableFuture<?>) result;
                // Encadenamos el callback para registrar performance y errores SIN bloquear el hilo llamador.
                return cf.whenComplete((r, ex) -> {
                    long elapsed = System.currentTimeMillis() - start;
                    if (ex == null) {
                        System.out.println("[PERFORMANCE] " + idStr + " procesado en " + elapsed + " ms");
                        successCount.incrementAndGet();
                    } else {
                        errorCount.incrementAndGet();
                        System.out.println("[ERROR] " + idStr + " falló: " + ex.getMessage());
                    }
                    System.out.println("--- Auditoría: Fin de proceso para " + idStr + " ---");
                });
            } else {
                long elapsed = System.currentTimeMillis() - start;
                System.out.println("[PERFORMANCE] " + idStr + " procesado en " + elapsed + " ms");
                successCount.incrementAndGet();
                System.out.println("--- Auditoría: Fin de proceso para " + idStr + " ---");
                return result;
            }
        } catch (Throwable t) {
            errorCount.incrementAndGet();
            System.out.println("[ERROR] " + idStr + " falló: " + t.getMessage());
            System.out.println("--- Auditoría: Fin de proceso para " + idStr + " ---");
            throw t; // Para casos síncronos donde la excepción debe propagarse.
        }
    }

    public int getSuccessCount() { return successCount.get(); }
    public int getErrorCount() { return errorCount.get(); }

    private String getOrderId(Object[] args) {
        if (args != null && args.length > 0 && args[0] != null) {
            try {
                java.lang.reflect.Method m = args[0].getClass().getMethod("getId");
                Object val = m.invoke(args[0]);
                return "Pedido " + val;
            } catch (Exception e) {
                return args[0].toString();
            }
        }
        return "(desconocido)";
    }
}
