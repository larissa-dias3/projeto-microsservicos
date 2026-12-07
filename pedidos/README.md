# Microsserviço de Pedidos (`pedidos-service`)

Responsável pela geração de tokens JWT e pela criação, listagem e consulta detalhada de pedidos com comunicação via REST Client para o microsserviço de produtos (porta `8081`, banco PostgreSQL `pedido_db`).

## Endpoints
- `POST /auth/token` — Gera token JWT (público)
- `GET /pedidos` — Lista todos os pedidos (`USER`, `ADMIN`)
- `GET /pedidos/{id}` — Busca detalhes do pedido por ID consultando o serviço de produtos via REST Client (`USER`, `ADMIN`)
- `POST /pedidos` — Cria um novo pedido validando os produtos via REST Client (`USER`, `ADMIN`)
- `GET /q/health` — Health checks (`liveness` e `readiness`)
- `GET /q/metrics` — Métricas Prometheus

## Execução
- Com Docker Compose (na raiz do repositório): `docker compose up --build`
- Em modo dev (com Quarkus Dev Services no Docker): `./mvnw quarkus:dev` (ou `.\mvnw.cmd quarkus:dev` no Windows)

Para instruções completas do sistema, consulte o [README.md](../README.md) na raiz do projeto.
