# Gerenciamento de adoções

API REST em Spring Boot, organizada como projeto Maven. Para executá-la localmente, é necessário Java 21, Maven e Docker Desktop.

## Iniciar a API

### 1. Configure o ambiente

Crie um arquivo `.env` na raiz do projeto, com valores apenas para uso local. Ele é ignorado pelo Git:

```properties
DB_URL=jdbc:postgresql://localhost:5433/gerenciamento_adocoes
DB_USERNAME=adocoes
DB_PASSWORD=adocoes
DDL_AUTO=update
JWT_SECRET=troque-por-um-texto-longo-qualquer-para-uso-local
SWAGGER_ENABLED=true
```

| Variável | Para que serve |
|---|---|
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | Conexão com o banco. Os valores acima são os do `docker-compose.yml` |
| `DDL_AUTO` | Com `update`, a aplicação cria e atualiza as tabelas. Sem ela, o padrão é `none` |
| `JWT_SECRET` | Exigida pela configuração da aplicação |
| `SWAGGER_ENABLED` | Liga a documentação interativa, que vem desligada por padrão |

### 2. Inicie o banco e a aplicação

Na raiz do projeto, inicie o PostgreSQL:

```powershell
docker compose up -d db
```

Depois, em outro terminal, inicie a aplicação:

```powershell
mvn spring-boot:run
```

A API ficará disponível em `http://localhost:8080`. A documentação interativa fica em `http://localhost:8080/swagger-ui/index.html`.

O banco local usa a porta `5433` para não conflitar com um PostgreSQL já instalado na porta padrão.

Para parar o banco sem apagar os dados:

```powershell
docker compose stop db
```

### 3. Crie um usuário para o login

A aplicação não cria usuários automaticamente. Com ela já iniciada (é quando as tabelas são criadas), abra o banco:

```powershell
docker compose exec db psql -U adocoes -d gerenciamento_adocoes
```

E crie um usuário, apenas para uso local:

```sql
CREATE EXTENSION IF NOT EXISTS pgcrypto;

INSERT INTO usuarios (username, password_hash, enabled)
VALUES ('admin', crypt('admin', gen_salt('bf', 10)), true);
```

O usuário `admin` com senha `admin` é o padrão usado pelos testes de performance e pelos [testes com Rest Assured](https://github.com/giduol/gerenciamento-adocoes-api-restassured).

## Paginação das listagens

`GET /ongs`, `/animais`, `/adotantes` e `/adocoes` aceitam paginação opcional:

- Sem parâmetros, devolvem um array com todos os registros (usado nos selects do cadastro de adoção).
- Com `page` (começa em 0) e/ou `size` (1 a 100, padrão 20), devolvem uma página ordenada por id:

```json
{ "content": [ ... ], "page": 0, "size": 20, "totalElements": 137, "totalPages": 7 }
```

## Testes de performance

Há scripts k6 em [`performance/`](performance/README.md). Com a API rodando localmente:

```powershell
docker compose run --rm k6 run cenarios/smoke.js
```
