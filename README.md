# Projeto Final — Sistema de Produtos e Pedidos em Microsserviços (Quarkus + Docker)

Solução backend RESTful em arquitetura de microsserviços desenvolvida em Java 25 com Quarkus, PostgreSQL e Docker (compatível com **Linux, macOS e Windows**):

| Microsserviço | Porta | Banco PostgreSQL | Endpoints |
| :--- | :---: | :--- | :--- |
| **`produtos`** | `8082` | `produto_db` (`postgres-produtos`) | `GET /produtos`, `GET /produtos/{id}`, `POST /produtos` |
| **`pedidos`** | `8081` | `pedido_db` (`postgres-pedidos`) | `POST /auth/token`, `GET /pedidos`, `GET /pedidos/{id}`, `POST /pedidos` |

---

## 1. Executar Tudo com Docker Compose (Linux, macOS e Windows)

Pré-requisito: **Docker** (Docker Engine ou Docker Desktop). Não é necessário instalar PostgreSQL, Java ou Maven na máquina.

Na raiz do projeto, execute:

```bash
docker compose up --build
```

Isso sobe automaticamente:
- `postgres-produtos` (banco `produto_db`, porta host `5433` para não conflitar com PostgreSQL local na `5432`)
- `postgres-pedidos` (banco `pedido_db`, porta host `5434`)
- `produtos` (porta `8082`)
- `pedidos` (porta `8081`, comunicando-se internamente com `http://produtos:8082`)

Para derrubar os containers:
```bash
docker compose down
```

Para derrubar e limpar os volumes do banco:
```bash
docker compose down -v
```

---

## 2. Executar em Modo Desenvolvimento (Quarkus Dev Services + Docker)

Com o Docker em execução na máquina, o **Quarkus Dev Services** sobe automaticamente um container PostgreSQL para cada microsserviço — sem precisar configurar banco manualmente em nenhum sistema operacional:

**Terminal 1 — Produtos (porta 8082):**
```bash
cd produtos
./mvnw quarkus:dev
```

**Terminal 2 — Pedidos (porta 8081):**
```bash
cd pedidos
./mvnw quarkus:dev
```

*(No Windows PowerShell, use `.\mvnw.cmd quarkus:dev`.)*

*(Caso queira rodar sem Dev Services apontando para um PostgreSQL externo, defina `QUARKUS_DATASOURCE_JDBC_URL`, `QUARKUS_DATASOURCE_USERNAME` e `QUARKUS_DATASOURCE_PASSWORD`.)*

---

## 3. Fluxo de Uso (JWT + REST Client)

### Credenciais de autenticação (`POST http://localhost:8081/auth/token`)
- **Administrador (`ADMIN`, `USER`)**: `admin` / `admin123`
- **Cliente (`USER`)**: `cliente` / `cliente123`

### Exemplo com `curl` (Linux, macOS e Windows)

```bash
# 1. Obter token JWT
TOKEN=$(curl -s -X POST http://localhost:8081/auth/token \
  -H "Content-Type: application/json" \
  -d '{"usuario":"admin","senha":"admin123"}' | sed -n 's/.*"token":"\([^"]*\)".*/\1/p')

# 2. Cadastrar produto (servico de produtos - 8082)
curl -X POST http://localhost:8082/produtos \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"nome":"Notebook Dell","preco":4500.00}'

# 3. Listar produtos
curl -H "Authorization: Bearer $TOKEN" http://localhost:8082/produtos

# 4. Criar pedido (servico de pedidos - 8081 -> consulta produto via REST Client)
curl -X POST http://localhost:8081/pedidos \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"itens":[{"idProduto":1,"quantidade":2}]}'

# 5. Consultar detalhes do pedido (busca dados dos produtos via REST Client)
curl -H "Authorization: Bearer $TOKEN" http://localhost:8081/pedidos/1
```

---

## 4. Requisitos Não Funcionais

- **Segurança (JWT):** SmallRye JWT (chaves RSA `privateKey.pem` / `publicKey.pem`), endpoint `POST /auth/token`, `@RolesAllowed` nos endpoints e propagação automática do header `Authorization` no `ProductClient`.
- **Tolerância a Falhas:** SmallRye Fault Tolerance em `ProdutoIntegrationService` com `@Timeout`, `@Retry`, `@CircuitBreaker` e `@Fallback`.
- **Health Checks:** `/q/health`, `/q/health/live` e `/q/health/ready` em ambos os serviços (`8082` e `8081`).
- **Métricas:** Micrometer + Prometheus em `/q/metrics` nos dois serviços.
- **Observabilidade / Logging:** JBoss Logging estruturado nas operações, integrações e tratamento de erros.
