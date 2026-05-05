# Restaurante API - Fase 1 (FIAP)

Backend para sistema compartilhado de gestão de restaurantes. Implementado em **Spring Boot 3 + Java 17**, com **PostgreSQL** e **arquitetura hexagonal** (Ports & Adapters).

## Sumário

- [Stack](#stack)
- [Arquitetura](#arquitetura)
- [Como executar (Docker)](#como-executar-docker)
- [Variáveis de ambiente](#variáveis-de-ambiente)
- [Endpoints](#endpoints)
- [Swagger / OpenAPI](#swagger--openapi)
- [Coleção Postman](#coleção-postman)
- [Estrutura do banco](#estrutura-do-banco)
- [Estrutura do projeto](#estrutura-do-projeto)

## Stack

- Java 17, Spring Boot 3.3.x, Spring Data JPA, Bean Validation
- PostgreSQL 16
- springdoc-openapi (Swagger UI)
- BCrypt para hash de senha (via `spring-security-crypto`, sem Spring Security ativo)
- Maven + Docker multi-stage build

## Arquitetura

Arquitetura **hexagonal** (Ports & Adapters) em três camadas:

- **`domain/`** — núcleo do negócio. Modelos (`User`, `Address`, `UserType`), exceptions e portas (interfaces de entrada e saída). Sem dependências de framework.
- **`application/`** — casos de uso. `UserService` implementa todos os use cases orquestrando o domínio.
- **`infrastructure/`** — adapters concretos:
  - `adapter/in/web/v1/` — REST controllers, DTOs, mapper, exception handler (RFC 7807).
  - `adapter/out/persistence/` — JPA entity, Spring Data repository, mapper e adapter implementando `UserRepositoryPort`.
  - `adapter/out/security/` — `BCryptPasswordEncoderAdapter` implementando `PasswordEncoderPort`.
  - `config/` — `BeanConfig` (wiring) e `OpenApiConfig`.

Erros são padronizados em **RFC 7807 (ProblemDetail)**. Versionamento da API via prefixo `/api/v1`.

## Como executar (Docker)

Pré-requisitos: Docker Desktop com Compose plugin.

```bash
# 1. (Opcional) Crie um .env baseado em .env.example
cp .env.example .env

# 2. Suba app + banco
docker compose up --build

# 3. Aguarde o log "Started RestauranteApplication"
# A API estará disponível em http://localhost:8080
# Swagger UI:                  http://localhost:8080/swagger-ui.html
# OpenAPI JSON:                http://localhost:8080/v3/api-docs

# Para parar:
docker compose down

# Para zerar o banco também:
docker compose down -v
```

### Executar localmente sem Docker (opcional)

```bash
# Suba apenas o Postgres via Docker:
docker compose up db -d

# Em outro terminal, rode a aplicação:
./mvnw spring-boot:run    # ou: mvn spring-boot:run
```

## Variáveis de ambiente

| Variável            | Default                                       | Descrição                       |
|---------------------|-----------------------------------------------|---------------------------------|
| `POSTGRES_DB`       | `restaurante`                                 | Nome do banco                   |
| `POSTGRES_USER`     | `postgres`                                    | Usuário do banco                |
| `POSTGRES_PASSWORD` | `postgres`                                    | Senha do banco                  |
| `DB_URL`            | `jdbc:postgresql://db:5432/restaurante`       | URL JDBC (já apontando para o serviço `db` no Compose) |
| `SERVER_PORT`       | `8080`                                        | Porta HTTP da aplicação         |

## Endpoints

Base path: `/api/v1`

| Método | Endpoint                            | Descrição                               |
|--------|-------------------------------------|-----------------------------------------|
| POST   | `/api/v1/users`                     | Cadastra usuário (CUSTOMER ou RESTAURANT_OWNER) |
| GET    | `/api/v1/users`                     | Lista usuários (filtro opcional `?name=`) |
| GET    | `/api/v1/users/{id}`                | Busca por ID                            |
| PUT    | `/api/v1/users/{id}`                | **Atualiza dados** (não senha)          |
| PATCH  | `/api/v1/users/{id}/password`       | **Troca de senha** (endpoint exclusivo) |
| DELETE | `/api/v1/users/{id}`                | Exclui usuário                          |
| POST   | `/api/v1/auth/login`                | **Valida login e senha**                |

### Exemplos rápidos (curl)

```bash
# Cadastrar
curl -X POST http://localhost:8080/api/v1/users \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Maria Silva",
    "email": "maria@email.com",
    "login": "maria.silva",
    "password": "senhaSegura123",
    "type": "CUSTOMER",
    "address": {
      "street": "Av. Paulista", "number": "1578", "complement": "Apto 21",
      "city": "Sao Paulo", "state": "SP", "zipCode": "01310-200"
    }
  }'

# Login
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"login":"maria.silva","password":"senhaSegura123"}'

# Buscar por nome
curl "http://localhost:8080/api/v1/users?name=Maria"
```

### Resposta de erro (RFC 7807)

```json
{
  "type": "https://restaurante-api/errors/email-conflict",
  "title": "Conflito",
  "status": 409,
  "detail": "E-mail ja cadastrado: maria@email.com",
  "timestamp": "2026-05-05T12:34:56.789Z"
}
```

## Swagger / OpenAPI

- Swagger UI: <http://localhost:8080/swagger-ui.html>
- Spec JSON: <http://localhost:8080/v3/api-docs>

Cada endpoint tem `@Operation`, `@ApiResponses` e exemplos (`@ExampleObject`) com payloads de sucesso e de erro.

## Coleção Postman

Arquivo: [`postman/Restaurante-API.postman_collection.json`](postman/Restaurante-API.postman_collection.json)

Contém os cenários:

1. Cadastro válido (cliente)
2. Cadastro válido (dono de restaurante)
3. Cadastro inválido — e-mail duplicado
4. Cadastro inválido — campos obrigatórios
5. Buscar por ID
6. Buscar por nome
7. Listar todos
8. Atualizar usuário (sucesso)
9. Atualizar usuário (erro — id inexistente)
10. Trocar senha (sucesso)
11. Trocar senha (erro — senha atual incorreta)
12. Excluir usuário
13. Validar login (sucesso)
14. Validar login (erro — credenciais inválidas)

A primeira requisição salva `userId` automaticamente nas variáveis da coleção, e as demais reutilizam.

## Estrutura do banco

Tabela `users`:

| Coluna           | Tipo                  | Constraints              |
|------------------|-----------------------|--------------------------|
| `id`             | UUID                  | PK                       |
| `name`           | varchar(120)          | NOT NULL                 |
| `email`          | varchar(150)          | NOT NULL, **UNIQUE**     |
| `login`          | varchar(60)           | NOT NULL, UNIQUE         |
| `password`       | varchar(100)          | NOT NULL (hash BCrypt)   |
| `last_updated_at`| timestamp             | NOT NULL                 |
| `type`           | varchar(30)           | NOT NULL (`CUSTOMER` \| `RESTAURANT_OWNER`) |
| `street`         | varchar               | (Embedded Address)       |
| `number`         | varchar               |                          |
| `complement`     | varchar               |                          |
| `city`           | varchar               |                          |
| `state`          | varchar               |                          |
| `zip_code`       | varchar               |                          |

Índice `idx_users_name` em `name` para acelerar busca por nome.

## Estrutura do projeto

```
src/main/java/br/com/fiap/restaurante/
├── RestauranteApplication.java
├── domain/
│   ├── model/      User, Address, UserType
│   ├── exception/  DomainException + 4 subclasses
│   └── port/
│       ├── in/     CreateUserUseCase, UpdateUserUseCase, ...
│       └── out/    UserRepositoryPort, PasswordEncoderPort
├── application/
│   └── service/    UserService
└── infrastructure/
    ├── adapter/
    │   ├── in/web/    v1/UserController, v1/AuthController, dto/, mapper/, handler/
    │   └── out/
    │       ├── persistence/   entity/, repository/, mapper/, UserPersistenceAdapter
    │       └── security/      BCryptPasswordEncoderAdapter
    └── config/    BeanConfig, OpenApiConfig
```

## Decisões de design

- **Hexagonal**: domínio e aplicação ficam livres de Spring/JPA. Trocar PostgreSQL por outro banco é trivial.
- **`UserType` enum** em vez de herança JPA: mais simples, evita complexidade de strategy `JOINED`/`SINGLE_TABLE` e satisfaz "sistema deve contemplar dois tipos".
- **`Address` como Value Object/Embeddable**: imutável no domínio, mapeado como `@Embedded` na entidade.
- **Senha hashada com BCrypt** mesmo sem Spring Security — boa prática mínima.
- **ProblemDetail (RFC 7807)** em todos os erros, inclusive validação (com lista `errors` por campo).
- **Versionamento por URI** (`/api/v1`) — simples e explícito.
