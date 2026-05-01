# 🚌 TransportPro

Application de gestion du transport du personnel.

## Stack Technique
- **Java 21 LTS** + **Spring Boot 4.0.5**
- **Angular 21**
- **Architecture** : Microservices + Hexagonale + DDD + CQRS
- **Messaging** : Apache Kafka + Avro + Schema Registry
- **BDD** : PostgreSQL + Redis + Liquibase
- **Cloud** : AWS EKS + ECR + RDS + S3
- **CI/CD** : GitHub Actions + Terraform + Kubernetes
- **Observabilité** : Prometheus + Grafana + ELK + OpenTelemetry
- **Sécurité** : Keycloak + OAuth2/OIDC + Spring Security 7

## Microservices

| Service | Port | Status |
|---------|------|--------|
| api-gateway | 8080 | A venir |
| auth-service | 8081 | Généré |
| employee-service | 8082 | A venir |
| vehicle-service | 8083 | A venir |
| driver-service | 8084 | A venir |
| planning-service | 8085 | A venir |
| booking-service | 8086 | A venir |
| tracking-service | 8087 | A venir |
| notification-service | 8088 | A venir |
| reporting-service | 8089 | A venir |

## Demarrage local

```bash
# 1. Lancer l'infrastructure
docker-compose up -d

# 2. Lancer un service
cd auth-service
mvn spring-boot:run -Plocal
```

## Architecture

Chaque microservice suit l'architecture hexagonale :
```
domain/            <- Coeur metier pur (0 dependance externe)
  model/           <- Entites et Aggregates
  valueobject/     <- Value Objects immuables
  event/           <- Domain Events
  port/in/         <- Use Cases (interfaces)
  port/out/        <- Repositories (interfaces)
  service/         <- Domain Services

application/       <- Orchestration
  dto/             <- Data Transfer Objects
  usecase/         <- Implementations des use cases

infrastructure/    <- Adaptateurs techniques
  in/web/          <- REST Controllers
  out/persistence/ <- JPA Adapters
  out/messaging/   <- Kafka Adapters
  out/keycloak/    <- Keycloak Adapter
```
