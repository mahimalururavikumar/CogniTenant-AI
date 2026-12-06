# Architecture Decision Records (ADRs)

This document records the key architectural and technology decisions for **CogniTenant AI**.

---

## ADR-001: Multi-Module Maven Project Structure
- **Decision:** Use a parent `pom.xml` managing `common`, `auth-service`, and subsequent microservices (`gateway-service`, `document-service`, `chat-service`, `metering-service`).
- **Context:** Multiple Spring Boot microservices share BOM versions (Spring Boot 3.4.3, Spring Cloud 2024.0.0, Spring AI 1.0.0, JJWT 0.12.6) and shared contracts (`common`).
- **Rationale:** Centralizing `dependencyManagement` in the parent POM prevents version drift across services, simplifies CI builds (`mvn test`), and aligns with enterprise Spring Boot microservice repositories.

## ADR-002: Java 21 with Virtual Threads Enabled
- **Decision:** Target Java 21 LTS and enable `spring.threads.virtual.enabled=true` in all services.
- **Context:** Microservices in this platform perform heavy I/O (PostgreSQL queries, HTTP calls to LLM providers, Kafka publishing).
- **Rationale:** Project Loom virtual threads allow high-concurrency blocking I/O (JDBC, JPA, synchronous REST clients) without thread-pool exhaustion or the complexity of rewriting every layer in reactive WebFlux. (Spring Cloud Gateway remains reactive Netty as required by Spring Cloud Gateway.)

## ADR-003: Flyway + MySQL 8 (No H2 In-Memory Substitutes)
- **Decision:** Use Flyway (`flyway-core` + `flyway-mysql`) with `spring.jpa.hibernate.ddl-auto=validate` and real MySQL 8 for relational persistence and Testcontainers for integration tests (replacing the initial PostgreSQL choice per user update).
- **Context:** Phase 1 & Phase 2 require strict relational multi-tenancy (`tenant_<slug>` schemas/databases in MySQL) and predictable DDL evolution.
- **Rationale:** H2 cannot faithfully emulate MySQL schema/database isolation, `JSON` columns, or engine locking semantics. Validating Hibernate mappings against Flyway migrations guarantees parity between dev, test, and production. Note: Because MySQL does not support PgVector, Phase 3/4 vector storage will require either a dedicated vector store (e.g., Qdrant/PgVector sidecar) or an alternative Spring AI `VectorStore` implementation.

## ADR-004: JJWT 0.12.x for Stateless JWT Authentication
- **Decision:** Use `io.jsonwebtoken` (`jjwt-api`, `jjwt-impl`, `jjwt-jackson`) 0.12.6 in `auth-service` and `gateway-service`.
- **Context:** Tokens must carry custom multi-tenant claims (`sub`, `tid`, `role`) and be validated both at the Gateway edge and within downstream services, while staying compatible with an external IdP (e.g., Keycloak) in future iterations.
- **Rationale:** JJWT 0.12.x provides a clean, non-deprecated fluent API (`Jwts.builder()`, `Jwts.parser().verifyWith(...)`) with strong typing and standard HMAC/RSA signing support.
