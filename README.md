# Simulación de Procesamiento de Pedidos con AOP (Spring Boot) - Async

**Miembros del grupo:**
- Pablo Lozano

## Descripción breve
Este proyecto simula el procesamiento concurrente de pedidos en una tienda online usando métodos asíncronos (@Async). Cada pedido se procesa en un hilo independiente y las tareas transversales como auditoría, control de rendimiento y manejo de excepciones se implementan con AOP.

## Diagramas

### Diagrama de Clases

```mermaid
classDiagram
    class OrderAopSimulationApplication {
        <<SpringBootApplication>>
        +main(String[] args)
        +run(OrderService, ConfigurableApplicationContext, OrderProvider) CommandLineRunner
    }
    
    class Order {
        -int id
        -double total
        -String customerName
        +Order(int, double, String)
        +getId() int
        +getTotal() double
        +getCustomerName() String
        +toString() String
    }
    
    class OrderProvider {
        <<interface>>
        +loadOrders() List~Order~
    }
    
    class SampleOrderProvider {
        <<Component>>
        +loadOrders() List~Order~
    }
    
    class OrderService {
        <<Service>>
        +processOrderAsync(Order) CompletableFuture~Void~
        -simulateStep(String, int, int)
    }
    
    class Auditable {
        <<annotation>>
    }
    
    class AuditAspect {
        <<Aspect>>
        <<Component>>
        -AtomicInteger successCount
        -AtomicInteger errorCount
        +auditableMethods()
        +aroundAuditable(ProceedingJoinPoint) Object
        +getSuccessCount() int
        +getErrorCount() int
        -getOrderId(Object[]) String
    }
    
    OrderAopSimulationApplication ..> OrderProvider : uses
    OrderAopSimulationApplication ..> OrderService : uses
    OrderAopSimulationApplication ..> Order : creates
    SampleOrderProvider ..|> OrderProvider : implements
    SampleOrderProvider ..> Order : creates
    OrderService ..> Order : processes
    OrderService ..> Auditable : annotated with
    AuditAspect ..> Auditable : intercepts
    AuditAspect ..> OrderService : advises
```

### Diagrama de Secuencia

```mermaid
sequenceDiagram
    participant Main as OrderAopSimulationApplication
    participant Provider as OrderProvider
    participant Service as OrderService
    participant Aspect as AuditAspect
    participant Thread as Async Thread Pool
    
    Main->>Main: Spring Boot inicia contexto
    Main->>Provider: loadOrders()
    Provider-->>Main: List<Order> (10 pedidos)
    
    loop Para cada pedido
        Main->>Main: Log pedido recibido
    end
    
    loop Procesamiento asíncrono de cada pedido
        Main->>Service: processOrderAsync(order)
        Service->>Aspect: @Around intercepta llamada
        Aspect->>Aspect: Log inicio auditoría
        Aspect->>Aspect: Registra timestamp inicio
        Aspect->>Thread: Ejecuta método async
        Thread->>Thread: Verificar stock (simula 200-1000ms)
        
        alt Fallo aleatorio stock (~10%)
            Thread->>Thread: RuntimeException
            Thread-->>Aspect: CompletableFuture con excepción
            Aspect->>Aspect: errorCount++
            Aspect->>Aspect: Log error
        else Éxito stock
            Thread->>Thread: Procesar pago (simula 300-1200ms)
            
            alt Fallo aleatorio pago (~10%)
                Thread->>Thread: RuntimeException
                Thread-->>Aspect: CompletableFuture con excepción
                Aspect->>Aspect: errorCount++
                Aspect->>Aspect: Log error
            else Éxito pago
                Thread->>Thread: Preparar envío (simula 200-1500ms)
                Thread-->>Aspect: CompletableFuture completado
                Aspect->>Aspect: successCount++
                Aspect->>Aspect: Calcular tiempo transcurrido
                Aspect->>Aspect: Log performance
            end
        end
        
        Aspect->>Aspect: Log fin auditoría
        Aspect-->>Service: CompletableFuture<Void>
        Service-->>Main: CompletableFuture<Void>
    end
    
    Main->>Main: CompletableFuture.allOf().join()
    Main->>Main: Espera finalización de todos
    Main->>Main: Log procesamiento finalizado
    Main->>Main: System.exit(0)
```

## Estructura y explicación (línea por archivo)
- `pom.xml` → Configuración Maven y dependencias (Spring Boot, AOP).
- `src/main/java/com/example/ordaop/OrderAopSimulationApplication.java` → Clase principal que inicia el contexto y delega la obtención de pedidos en `OrderProvider`. Usa @EnableAsync y espera la finalización con CompletableFuture.allOf(...).join().
- `src/main/java/com/example/ordaop/orders/Order.java` → Clase que representa un pedido (id, total, customerName).
- `src/main/java/com/example/ordaop/orders/provider/OrderProvider.java` → Contrato para obtener pedidos desde cualquier fuente (archivo, REST, BD, etc.).
- `src/main/java/com/example/ordaop/orders/provider/SampleOrderProvider.java` → Implementación por defecto que devuelve los 10 pedidos de ejemplo originales.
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

## Extender la fuente de pedidos

Para cambiar el origen de los pedidos, crea tu propio bean que implemente `OrderProvider`:

```java
@Component
@Primary  // Para que Spring use esta implementación en lugar de SampleOrderProvider
public class DatabaseOrderProvider implements OrderProvider {
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Override
    public List<Order> loadOrders() {
        // Cargar pedidos desde base de datos, API, archivo, etc.
        return orderRepository.findPendingOrders();
    }
}
```

Spring detectará automáticamente tu implementación y la usará en lugar de `SampleOrderProvider`.

## Nota
- El servicio simula fallos aleatorios (~10% en verificación de stock y ~10% en pago) para demostrar el manejo de excepciones en procesos asíncronos.
- Ajusta los tiempos y probabilidades en `OrderService` si deseas modificar la simulación.

