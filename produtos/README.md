# Microsserviço de Produtos (`produtos-service`)

Serviço responsável pelo cadastro e consulta de produtos no catálogo (porta `8082`, banco PostgreSQL `produto_db`).

## Endpoints
- `GET /produtos`: lista todos os produtos (`USER`, `ADMIN`)
- `GET /produtos/{id}`: busca um produto por ID (`USER`, `ADMIN`)
- `POST /produtos`: cadastra um novo produto (`ADMIN`)
- `GET /q/health`: health checks (`liveness` e `readiness`)
- `GET /q/metrics`: métricas Prometheus

## Execução
- Docker Compose (na raiz): `docker compose up --build`
- Modo dev: `./mvnw quarkus:dev` (Windows: `.\mvnw.cmd quarkus:dev`)

Documentação geral em [README.md](../README.md).
