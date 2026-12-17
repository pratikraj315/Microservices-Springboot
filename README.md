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


