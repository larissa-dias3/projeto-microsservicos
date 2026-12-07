# Microsserviço de Produtos (`produtos-service`)

Responsável pelo cadastro e consulta de produtos no catálogo (porta `8082`, banco PostgreSQL `produto_db`).

## Endpoints
- `GET /produtos` — Lista todos os produtos (`USER`, `ADMIN`)
- `GET /produtos/{id}` — Busca um produto por ID (`USER`, `ADMIN`)
- `POST /produtos` — Cadastra um novo produto (`ADMIN`)
- `GET /q/health` — Health checks (`liveness` e `readiness`)
- `GET /q/metrics` — Métricas Prometheus

## Execução
- Com Docker Compose (na raiz do repositório): `docker compose up --build`
- Em modo dev (com Quarkus Dev Services no Docker): `./mvnw quarkus:dev` (ou `.\mvnw.cmd quarkus:dev` no Windows)

Para instruções completas do sistema, consulte o [README.md](../README.md) na raiz do projeto.
