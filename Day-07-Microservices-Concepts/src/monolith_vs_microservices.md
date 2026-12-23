# Module Dependencies in Student Management Monolith

1. **Student Module** -> depends on Department Module
2. **Course Module** -> depends on Department Module
3. **Marks Module** -> depends on Student Module and Course Module
4. **Department Module** -> core lookup module

Converting these into microservices isolates each schema, exposes REST APIs, registers them with Eureka, routes through Spring Cloud Gateway, and uses Apache Kafka for asynchronous event propagation (`CLOSED -> OPEN -> HALF_OPEN` circuit breaker states via Resilience4J).
