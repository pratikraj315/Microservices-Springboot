# Microservices Demo (Spring Boot 3 + Spring Cloud)

```
Client ──> API Gateway :8080 ──┬──> product-service :8081 (H2 productdb)
                │              └──> order-service   :8082 (H2 orderdb) ──Feign──> product-service
                └── all services register with Eureka Discovery Server :8761
```

| Service          | Port | Concept it demonstrates                                   |
|------------------|------|-----------------------------------------------------------|
| discovery-server | 8761 | Service registry / discovery (Eureka)                     |
| api-gateway      | 8080 | Single entry point, routing, client-side load balancing   |
| product-service  | 8081 | Independent service with its own DB                       |
| order-service    | 8082 | Inter-service call (OpenFeign), circuit breaker, fallback |

## Run (Java 17+, Maven 3.8+) - start in this order, each in its own terminal
```
mvn clean install -DskipTests
mvn -pl discovery-server spring-boot:run
mvn -pl product-service  spring-boot:run
mvn -pl order-service    spring-boot:run
mvn -pl api-gateway      spring-boot:run
```
Eureka dashboard: http://localhost:8761

## Try it (everything goes through the gateway)
```
curl localhost:8080/api/products
curl localhost:8080/api/products/1
curl -X POST localhost:8080/api/orders -H "Content-Type: application/json" -d '{"productId":1,"quantity":2}'
curl localhost:8080/api/orders
curl localhost:8080/api/products/1                      # stock went 10 -> 8
curl -X POST localhost:8080/api/orders -H "Content-Type: application/json" -d '{"productId":1,"quantity":999}'   # 409 insufficient stock
curl -X POST localhost:8080/api/orders -H "Content-Type: application/json" -d '{"productId":99,"quantity":1}'    # 404
```

## Demo resilience (great for interviews)
1. Stop product-service (Ctrl+C).
2. Place an order -> you get a clean **503** from the fallback, not a stack trace.
3. Check `curl localhost:8082/actuator/health` / `/actuator/circuitbreakers` - after a few failures the circuit is OPEN and calls fail instantly.
4. Restart product-service; after ~10s the circuit goes HALF_OPEN and recovers.

## Demo load balancing
Start a 2nd product-service: `mvn -pl product-service spring-boot:run -Dspring-boot.run.arguments=--server.port=8083`
Both appear in Eureka; order-service round-robins between them. (Note: each has its own in-memory DB, which is itself a lesson about stateless services and shared data.)

## Interview talking points
- **Why microservices?** Independent deploy/scale/tech, fault isolation, team autonomy. Cost: network calls, distributed data, ops complexity.
- **Database per service**: product and order each own their data. No shared DB, no cross-service joins - order stores only `productId`.
- **Service discovery**: services register with Eureka by name; callers use `lb://product-service` / `@FeignClient(name=...)`, never IPs.
- **API Gateway**: one public entry; routing, and the place for auth, rate-limiting, CORS.
- **Sync communication**: OpenFeign (REST). Alternative: async messaging (Kafka/RabbitMQ) for loose coupling.
- **Resilience**: circuit breaker + timeout + fallback (Resilience4j). Prevents cascading failures.
- **Known gaps / "what would you add next"** (say these - it shows depth):
  - Distributed transaction problem: if saving the order fails after stock is reserved, stock is lost -> **Saga pattern** with compensating action or events (outbox).
  - **Centralized config** (Spring Cloud Config), **security** (OAuth2/JWT at gateway), **distributed tracing** (Micrometer Tracing + Zipkin), centralized logging (ELK), **Docker/Kubernetes** (K8s replaces Eureka with its own service discovery), **contract tests**, idempotency keys for order placement.
