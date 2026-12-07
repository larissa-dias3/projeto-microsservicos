# Projeto Final — Sistema de Produtos e Pedidos em Microsserviços (Quarkus + Docker)

Solução backend RESTful em arquitetura de microsserviços desenvolvida em Java 25 com Quarkus, PostgreSQL e Docker (compatível com **Linux, macOS e Windows**):

| Microsserviço | Porta | Banco PostgreSQL | Endpoints |
| :--- | :---: | :--- | :--- |
| **`produtos`** | `8082` | `produto_db` (`postgres-produtos`) | `GET /produtos`, `GET /produtos/{id}`, `POST /produtos` |
| **`pedidos`** | `8081` | `pedido_db` (`postgres-pedidos`) | `POST /auth/token`, `GET /pedidos`, `GET /pedidos/{id}`, `POST /pedidos` |

---

## 1. Como Executar o Projeto (`prod` vs `dev`)

O projeto suporta dois perfis do Quarkus, ambos utilizando PostgreSQL via Docker. **Escolha apenas uma opção por vez** (não execute as duas juntas, pois ambas usam as portas `8081` e `8082`):

| Característica | Opção 1 — Docker Compose (Perfil `prod`) | Opção 2 — Modo Desenvolvimento (Perfil `dev`) |
| :--- | :--- | :--- |
| **Comando** | `docker compose up --build` (na raiz) | `./mvnw quarkus:dev` (em `produtos` e `pedidos`) |
| **Quando usar** | **Recomendada para rodar e apresentar o projeto** | Apenas para desenvolver com *live reload* |
| **Banco PostgreSQL** | Containers `postgres-produtos` e `postgres-pedidos` com **volumes persistentes** | **Quarkus Dev Services** sobe containers temporários (apagados ao encerrar) |
| **Requisitos na máquina** | Apenas **Docker** (não precisa de Java/Maven) | **Docker** + **Java 25** |
| **Recursos extras** | Aplicação compilada em container (pronta para produção) | *Live reload* e Dev UI (`/q/dev`) |

---

### Opção 1 — Docker Compose (Perfil `prod` — Recomendada)
Pré-requisito: **Docker** (Docker Desktop ou Docker Engine). **Não** é necessário rodar `./mvnw`, nem instalar Java, Maven ou PostgreSQL na máquina.

Na raiz do projeto, execute:

```bash
docker compose up --build
```

Isso compila as imagens multi-stage e sobe automaticamente os 4 containers em perfil **`prod`**:
- `postgres-produtos` (banco `produto_db`, porta host `5433` para não conflitar com PostgreSQL local na `5432`)
- `postgres-pedidos` (banco `pedido_db`, porta host `5434`)
- `produtos` (porta `8082`)
- `pedidos` (porta `8081`, comunicando-se internamente com `http://produtos:8082`)

Comandos úteis do Docker Compose:
```bash
# Subir em segundo plano (sem travar o terminal)
docker compose up -d --build

# Ver status dos containers
docker compose ps

# Parar e remover containers (mantém os dados salvos nos volumes)
docker compose down

# Parar, remover containers e zerar os bancos de dados
docker compose down -v
```

---

### Opção 2 — Modo Desenvolvimento (Perfil `dev` + Quarkus Dev Services)
Use esta opção caso queira desenvolver com *live reload* e acesso à Dev UI do Quarkus.

1. **Se o Docker Compose estiver rodando, pare-o primeiro** (para liberar as portas `8081` e `8082`), mantendo o Docker aberto:
   ```bash
   docker compose down
   ```

2. **Abra dois terminais** e suba cada microsserviço:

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

3. O Quarkus ativará o perfil **`dev`**, subirá automaticamente um container PostgreSQL temporário (`postgres:17-alpine`) para cada serviço e disponibilizará a Dev UI em:
   - `http://localhost:8082/q/dev` (Produtos)
   - `http://localhost:8081/q/dev` (Pedidos)

   Para encerrar, pressione `q` (ou `Ctrl + C`) em cada terminal — os bancos temporários são removidos automaticamente.

---

## 2. Credenciais de Autenticação (JWT)

Endpoint público: `POST http://localhost:8081/auth/token`

| Usuário | Senha | Perfis (Roles) | Permissões |
| :--- | :--- | :--- | :--- |
| `admin` | `admin123` | `ADMIN`, `USER` | Cadastrar e consultar produtos; criar, listar e detalhar pedidos |
| `cliente` | `cliente123` | `USER` | Consultar produtos; criar, listar e detalhar pedidos (`POST /produtos` retorna `403`) |

---

## 3. Como Testar a API

### A) Pelo Postman (Passo a Passo)

1. **Gerar o Token JWT**
   - **Método e URL:** `POST http://localhost:8081/auth/token`
   - **Aba Body → raw → JSON:**
     ```json
     {
       "usuario": "admin",
       "senha": "admin123"
     }
     ```
   - Clique em **Send** → resposta `200 OK`. Copie o valor do campo `"token"` retornado.

2. **Cadastrar um Produto (`produtos`)**
   - **Método e URL:** `POST http://localhost:8082/produtos`
   - **Aba Authorization → Type:** `Bearer Token` → cole o token copiado no campo **Token**.
   - **Aba Body → raw → JSON:**
     ```json
     {
       "nome": "Notebook Dell",
       "preco": 4500.00
     }
     ```
   - Clique em **Send** → resposta `201 Created` (anote o `id` gerado, ex.: `1`).

3. **Listar Produtos e Buscar por ID (`produtos`)**
   - `GET http://localhost:8082/produtos` (com `Bearer Token`) → `200 OK`
   - `GET http://localhost:8082/produtos/1` (com `Bearer Token`) → `200 OK`

4. **Criar um Pedido (`pedidos` → chama `produtos` via REST Client)**
   - **Método e URL:** `POST http://localhost:8081/pedidos`
   - **Aba Authorization → Type:** `Bearer Token` → cole o token.
   - **Aba Body → raw → JSON:**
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
   - Clique em **Send** → resposta `201 Created` com `data`, `valorTotal` calculado e detalhes dos itens.

5. **Listar Pedidos e Consultar Detalhes por ID (`pedidos`)**
   - `GET http://localhost:8081/pedidos` (com `Bearer Token`) → `200 OK`
   - `GET http://localhost:8081/pedidos/1` (com `Bearer Token`) → `200 OK` (busca nome e preço atuais do produto via REST Client)

6. **Testar Observabilidade (sem necessidade de token)**
   - Health Checks: `GET http://localhost:8082/q/health` e `GET http://localhost:8081/q/health`
   - Métricas Prometheus: `GET http://localhost:8082/q/metrics` e `GET http://localhost:8081/q/metrics`

---

### B) Pelo PowerShell (Windows)

```powershell
# 1. Obter token JWT (admin)
$auth = Invoke-RestMethod -Method Post -Uri http://localhost:8081/auth/token `
  -ContentType "application/json" `
  -Body '{"usuario":"admin","senha":"admin123"}'
$headers = @{ Authorization = "Bearer $($auth.token)" }

# 2. Cadastrar produto (servico de produtos - 8082)
$prod = Invoke-RestMethod -Method Post -Uri http://localhost:8082/produtos `
  -Headers $headers -ContentType "application/json" `
  -Body '{"nome":"Notebook Dell","preco":4500.00}'
$prod

# 3. Listar produtos e buscar por ID
Invoke-RestMethod -Method Get -Uri http://localhost:8082/produtos -Headers $headers
Invoke-RestMethod -Method Get -Uri "http://localhost:8082/produtos/$($prod.id)" -Headers $headers

# 4. Criar pedido (servico de pedidos - 8081 -> consulta produto via REST Client)
$pedido = Invoke-RestMethod -Method Post -Uri http://localhost:8081/pedidos `
  -Headers $headers -ContentType "application/json" `
  -Body "{`"itens`":[{`"idProduto`":$($prod.id),`"quantidade`":2}]}"
$pedido | ConvertTo-Json -Depth 5

# 5. Listar pedidos e consultar detalhes por ID
Invoke-RestMethod -Method Get -Uri http://localhost:8081/pedidos -Headers $headers
Invoke-RestMethod -Method Get -Uri "http://localhost:8081/pedidos/$($pedido.id)" -Headers $headers | ConvertTo-Json -Depth 5

# 6. Verificar Health Checks
Invoke-RestMethod -Uri http://localhost:8082/q/health | ConvertTo-Json -Depth 5
Invoke-RestMethod -Uri http://localhost:8081/q/health | ConvertTo-Json -Depth 5
```

---

### C) Pelo `curl` (Linux, macOS e Git Bash)

```bash
# 1. Obter token JWT (admin)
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
- **Tolerância a Falhas:** SmallRye Fault Tolerance em `ProdutoIntegrationService` com `@Timeout`, `@Retry`, `@CircuitBreaker` e `@Fallback` (retorna `503` ao criar pedido e degradação graciosa ao consultar por ID se `produtos` estiver indisponível).
- **Health Checks:** `/q/health`, `/q/health/live` e `/q/health/ready` em ambos os serviços (`8082` e `8081`).
- **Métricas:** Micrometer + Prometheus em `/q/metrics` nos dois serviços.
- **Observabilidade / Logging:** JBoss Logging estruturado nas operações, integrações e tratamento de erros.
