# Architecture

```mermaid
flowchart LR
  S[Student JavaFX Client] -->|HTTPS / JSON + JWT| API[Spring Boot REST API]
  A[Admin JavaFX Client] -->|HTTPS / JSON + JWT| API
  API --> JPA[Spring Data JPA]
  JPA --> DB[(MySQL)]
  API --> FS[(Image storage)]
```

The desktop client does not connect to the database. The API validates input, authenticates the caller, enforces ownership and role checks, and persists data.
