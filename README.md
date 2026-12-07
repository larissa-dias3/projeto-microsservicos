# Sistema de Produtos e Pedidos (Microsserviços com Quarkus)

Aplicação backend RESTful em arquitetura de microsserviços desenvolvida em Java 25 com Quarkus, PostgreSQL e Docker.

## Arquitetura

| Serviço | Porta | Banco de Dados | Endpoints |
| :--- | :---: | :--- | :--- |
| `produtos` | `8082` | `produto_db` (`postgres-produtos`) | `GET /produtos`, `GET /produtos/{id}`, `POST /produtos` |
| `pedidos` | `8081` | `pedido_db` (`postgres-pedidos`) | `POST /auth/token`, `GET /pedidos`, `GET /pedidos/{id}`, `POST /pedidos` |

O serviço `pedidos` comunica-se com o serviço `produtos` via MicroProfile REST Client para validar produtos na criação de pedidos (`POST /pedidos`) e enriquecer os dados dos itens na consulta detalhada (`GET /pedidos/{id}`).

## Execução

O projeto pode ser executado em dois perfis distintos (não executar ambos simultaneamente devido às portas `8081` e `8082`):

| Perfil | Comando | Banco de Dados | Requisitos |
| :--- | :--- | :--- | :--- |
| `prod` (Docker Compose) | `docker compose up --build` | PostgreSQL em containers com volumes persistentes | Docker |
| `dev` (Quarkus Dev Services) | `./mvnw quarkus:dev` | PostgreSQL em containers temporários gerenciados pelo Quarkus | Docker e Java 25 |

### Docker Compose (`prod`)

Na raiz do projeto:

```bash
docker compose up --build
```

Serviços inicializados:
- `postgres-produtos`: banco `produto_db` (porta host `5433`)
- `postgres-pedidos`: banco `pedido_db` (porta host `5434`)
- `produtos`: porta `8082`
- `pedidos`: porta `8081` (comunicação interna via `http://produtos:8082`)

Outros comandos:

```bash
# Executar em background
docker compose up -d --build

# Verificar status dos containers
docker compose ps

# Parar containers mantendo os volumes
docker compose down

# Parar containers e remover volumes
docker compose down -v
```

### Modo de desenvolvimento (`dev`)

Com o Docker em execução e sem o Docker Compose ativo (`docker compose down`), iniciar cada serviço em um terminal separado:

```bash
# Terminal 1 - Produtos (8082)
cd produtos
./mvnw quarkus:dev
```

```bash
# Terminal 2 - Pedidos (8081)
cd pedidos
./mvnw quarkus:dev
```

No Windows PowerShell, utilizar `.\mvnw.cmd quarkus:dev`.

Dev UI disponível em:
- `http://localhost:8082/q/dev`
- `http://localhost:8081/q/dev`

## Autenticação (JWT)

A autenticação é feita via `POST http://localhost:8081/auth/token`.

| Usuário | Senha | Perfis | Permissões |
| :--- | :--- | :--- | :--- |
| `admin` | `admin123` | `ADMIN`, `USER` | Cadastro e consulta de produtos; criação e consulta de pedidos |
| `cliente` | `cliente123` | `USER` | Consulta de produtos; criação e consulta de pedidos |

## Uso da API

### Postman

1. **Gerar token JWT**
   - `POST http://localhost:8081/auth/token`
   - Body (`raw` / `JSON`):
     ```json
     {
       "usuario": "admin",
       "senha": "admin123"
     }
     ```
   - Retorna `200 OK` com o campo `token`.

2. **Cadastrar produto**
   - `POST http://localhost:8082/produtos`
   - Authorization: `Bearer Token` (valor do campo `token`)
   - Body (`raw` / `JSON`):
     ```json
     {
       "nome": "Notebook Dell",
       "preco": 4500.00
     }
     ```
   - Retorna `201 Created`.

3. **Listar e consultar produtos**
   - `GET http://localhost:8082/produtos` (`Bearer Token`)
   - `GET http://localhost:8082/produtos/1` (`Bearer Token`)

4. **Criar pedido**
   - `POST http://localhost:8081/pedidos`
   - Authorization: `Bearer Token`
   - Body (`raw` / `JSON`):
     ```json
     {
       "itens": [
         {
           "idProduto": 1,
           "quantidade": 2
         }
       ]
     }
     ```
   - Retorna `201 Created` com `data`, `valorTotal` e itens detalhados.

5. **Listar e consultar pedidos**
   - `GET http://localhost:8081/pedidos` (`Bearer Token`)
   - `GET http://localhost:8081/pedidos/1` (`Bearer Token`)

6. **Health Checks e Métricas (públicos)**
   - `GET http://localhost:8082/q/health` e `GET http://localhost:8081/q/health`
   - `GET http://localhost:8082/q/metrics` e `GET http://localhost:8081/q/metrics`

### PowerShell

```powershell
# 1. Obter token JWT
$auth = Invoke-RestMethod -Method Post -Uri http://localhost:8081/auth/token `
  -ContentType "application/json" `
  -Body '{"usuario":"admin","senha":"admin123"}'
$headers = @{ Authorization = "Bearer $($auth.token)" }

# 2. Cadastrar produto
$prod = Invoke-RestMethod -Method Post -Uri http://localhost:8082/produtos `
  -Headers $headers -ContentType "application/json" `
  -Body '{"nome":"Notebook Dell","preco":4500.00}'
$prod

# 3. Listar e buscar produto por ID
Invoke-RestMethod -Method Get -Uri http://localhost:8082/produtos -Headers $headers
Invoke-RestMethod -Method Get -Uri "http://localhost:8082/produtos/$($prod.id)" -Headers $headers

# 4. Criar pedido
$pedido = Invoke-RestMethod -Method Post -Uri http://localhost:8081/pedidos `
  -Headers $headers -ContentType "application/json" `
  -Body "{`"itens`":[{`"idProduto`":$($prod.id),`"quantidade`":2}]}"
$pedido | ConvertTo-Json -Depth 5

# 5. Listar e buscar detalhes do pedido por ID
Invoke-RestMethod -Method Get -Uri http://localhost:8081/pedidos -Headers $headers
Invoke-RestMethod -Method Get -Uri "http://localhost:8081/pedidos/$($pedido.id)" -Headers $headers | ConvertTo-Json -Depth 5

# 6. Health checks
Invoke-RestMethod -Uri http://localhost:8082/q/health | ConvertTo-Json -Depth 5
Invoke-RestMethod -Uri http://localhost:8081/q/health | ConvertTo-Json -Depth 5
```

### curl (Linux, macOS e Git Bash)

```bash
# 1. Obter token JWT
TOKEN=$(curl -s -X POST http://localhost:8081/auth/token \
  -H "Content-Type: application/json" \
  -d '{"usuario":"admin","senha":"admin123"}' | sed -n 's/.*"token":"\([^"]*\)".*/\1/p')

# 2. Cadastrar produto
curl -X POST http://localhost:8082/produtos \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"nome":"Notebook Dell","preco":4500.00}'

# 3. Listar produtos
curl -H "Authorization: Bearer $TOKEN" http://localhost:8082/produtos

# 4. Criar pedido
curl -X POST http://localhost:8081/pedidos \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"itens":[{"idProduto":1,"quantidade":2}]}'

# 5. Consultar detalhes do pedido
curl -H "Authorization: Bearer $TOKEN" http://localhost:8081/pedidos/1
```

## Requisitos Não Funcionais

- **Segurança (JWT):** SmallRye JWT com chaves RSA (`privateKey.pem` e `publicKey.pem`), endpoint `POST /auth/token`, autorização com `@RolesAllowed` e propagação do header `Authorization` no `ProductClient`.
- **Tolerância a Falhas:** SmallRye Fault Tolerance em `ProdutoIntegrationService` com `@Timeout`, `@Retry`, `@CircuitBreaker` e `@Fallback`.
- **Health Checks:** Endpoints `/q/health`, `/q/health/live` e `/q/health/ready` com probes customizados em ambos os serviços.
- **Métricas:** Micrometer com registro Prometheus exposto em `/q/metrics`.
- **Logging:** JBoss Logging nas operações dos recursos, integrações e mapeamento de exceções.
