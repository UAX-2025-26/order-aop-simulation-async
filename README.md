# Simulación de Procesamiento de Pedidos con AOP (Spring Boot) - Async

**Miembros del grupo:**
- Pablo Lozano
- Javier Yustres

## Descripción breve
Este proyecto simula el procesamiento concurrente de pedidos en una tienda online usando métodos asíncronos (@Async). Cada pedido se procesa en un hilo independiente y las tareas transversales como auditoría, control de rendimiento y manejo de excepciones se implementan con AOP.

## Estructura y explicación (línea por archivo)
- `pom.xml` → Configuración Maven y dependencias (Spring Boot, AOP).
- `src/main/java/com/example/ordaop/OrderAopSimulationApplication.java` → Clase principal que lanza la simulación y crea 10 pedidos. Usa @EnableAsync y espera la finalización con CompletableFuture.allOf(...).join().
- `src/main/java/com/example/ordaop/orders/Order.java` → Clase que representa un pedido (id, total, customerName).
- `src/main/java/com/example/ordaop/service/OrderService.java` → Servicio que procesa cada pedido. Método `processOrderAsync` está anotado con `@Auditable` y `@Async`, devuelve `CompletableFuture<Void>`.
- `src/main/java/com/example/ordaop/annotations/Auditable.java` → Anotación personalizada usada para marcar métodos a auditar.
- `src/main/java/com/example/ordaop/aspects/AuditAspect.java` → Aspecto AOP que intercepta métodos `@Auditable`, registra inicio/fin, mide tiempo (si el método devuelve CompletableFuture espera su finalización) y captura excepciones.
- `src/main/resources/application.properties` → Configuraciones de Spring Boot (vacío por defecto).

## Cómo ejecutar
1. Descomprime el archivo `order-aop-simulation-async.zip`.
2. Desde la carpeta del proyecto, ejecutar:
   ```
   mvn clean package
   mvn spring-boot:run
   ```
   o ejecutar el jar generado en `target/` con `java -jar`.
3. Observarás en consola los logs de auditoría, performance y errores simulados.

## Nota
- El servicio simula fallos aleatorios (~10% en verificación de stock y ~10% en pago) para demostrar `@AfterThrowing`.
- Ajusta los tiempos y probabilidades en `OrderService` si deseas modificar la simulación.
