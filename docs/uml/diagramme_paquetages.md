# Diagramme de paquetages UML — `tn.iit.stages`

```mermaid
flowchart TD
  CSR["frontend-csr (Angular 19)"] -->|"HTTP/JSON + Bearer JWT"| API["controller.api (@RestController)"]
  SSR["templates (Thymeleaf)"] <--> MVC["controller.mvc (@Controller)"]

  API --> DTO["dto / mapper"]
  API --> SEC_JWT["security.jwt (JwtService / Filter)"]
  API --> EXC_REST["GlobalRestExceptionHandler"]

  MVC --> EXC_MVC["GlobalMvcExceptionHandler"]

  API --> SVC["service / service.impl"]
  MVC --> SVC

  SEC_JWT --> SEC["security (RBAC / BCrypt / UserDetails)"]
  SVC --> REPO["repository (Spring Data JPA)"]
  REPO --> ENT["entity / entity.enums"]
  REPO --> DB[("MySQL 8 / H2")]
```

Ce diagramme illustre la séparation stricte entre les couches de présentation (CSR Angular et SSR Thymeleaf), la couche métier (`service`), et la couche de persistance (`repository` / `entity`).
