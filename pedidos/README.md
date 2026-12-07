# Microsserviço de Pedidos (`pedidos-service`)

Serviço responsável pela autenticação JWT e pela criação, listagem e consulta detalhada de pedidos com integração via REST Client ao serviço de produtos (porta `8081`, banco PostgreSQL `pedido_db`).

## Endpoints
- `POST /auth/token`: geração de token JWT (público)
- `GET /pedidos`: lista todos os pedidos (`USER`, `ADMIN`)
- `GET /pedidos/{id}`: busca detalhes do pedido por ID consultando o serviço de produtos via REST Client (`USER`, `ADMIN`)
- `POST /pedidos`: cria um novo pedido validando os produtos via REST Client (`USER`, `ADMIN`)
- `GET /q/health`: health checks (`liveness` e `readiness`)
- `GET /q/metrics`: métricas Prometheus

## Execução
- Docker Compose (na raiz): `docker compose up --build`
- Modo dev: `./mvnw quarkus:dev` (Windows: `.\mvnw.cmd quarkus:dev`)

Documentação geral em [README.md](../README.md).
