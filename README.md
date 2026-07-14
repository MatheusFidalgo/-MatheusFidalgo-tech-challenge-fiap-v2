# Restaurante API - Fase 2 (FIAP)

Backend para sistema compartilhado de gestão de restaurantes. Implementado em **Spring Boot 3 + Java 17**, com **PostgreSQL**, **arquitetura hexagonal / Clean Architecture** (Ports & Adapters), **Docker Compose** e **testes automatizados com cobertura JaCoCo (meta 80%)**.

> **Fase 2** expande a Fase 1 (cadastro de usuários) adicionando: **CRUD de Tipo de Usuário** (com associação a usuários), **CRUD de Restaurante** e **CRUD de Itens do Cardápio**.

## Sumário

- [Stack](#stack)
- [Novidades da Fase 2](#novidades-da-fase-2)
- [Arquitetura](#arquitetura)
- [Como executar (Docker)](#como-executar-docker)
- [Testes e cobertura](#testes-e-cobertura)
- [Variáveis de ambiente](#variáveis-de-ambiente)
- [Endpoints](#endpoints)
- [Swagger / OpenAPI](#swagger--openapi)
- [Coleção Postman](#coleção-postman)
- [Modelo de dados](#modelo-de-dados)
- [Estrutura do projeto](#estrutura-do-projeto)
- [Decisões de design](#decisões-de-design)

## Stack

- Java 17, Spring Boot 3.3.x, Spring Data JPA, Bean Validation
- PostgreSQL 16 (produção/execução) e H2 em memória (testes de integração)
- springdoc-openapi (Swagger UI)
- BCrypt para hash de senha (via `spring-security-crypto`, sem Spring Security ativo)
- JUnit 5, Mockito, Spring MockMvc, JaCoCo
- Maven + Docker multi-stage build

## Novidades da Fase 2

1. **Tipo de Usuário deixou de ser enum e virou entidade com CRUD.** É possível cadastrar, listar, atualizar e excluir tipos (ex: `Cliente`, `Dono de Restaurante`) e **associá-los a usuários existentes** via endpoint dedicado. Na primeira execução, um _seeder_ cria os tipos padrão `Cliente` e `Dono de Restaurante`.
2. **CRUD de Restaurante** — nome, endereço, tipo de cozinha, horário de funcionamento e dono (usuário existente, validado).
3. **CRUD de Itens do Cardápio** — nome, descrição, preço, disponibilidade apenas no restaurante e caminho da foto do prato. Cada item pertence a um restaurante existente (validado).
4. **Testes** unitários (domínio e services, com Mockito) e de integração (MockMvc + H2), com **JaCoCo** verificando cobertura mínima de 80% de linhas.

## Arquitetura

**Clean Architecture / Hexagonal (Ports & Adapters)** em três camadas, mantendo o núcleo livre de framework:

- **`domain/`** — núcleo do negócio. Modelos (`User`, `UserType`, `Restaurant`, `MenuItem`, `Address`), exceptions e **portas** (interfaces de entrada `port/in` e saída `port/out`). Sem dependências de Spring/JPA.
- **`application/`** — casos de uso. `UserService`, `UserTypeService`, `RestaurantService`, `MenuItemService` (POJOs) orquestram o domínio e as portas de saída.
- **`infrastructure/`** — adapters concretos:
  - `adapter/in/web/v1/` — REST controllers, DTOs, mappers e exception handler (RFC 7807).
  - `adapter/out/persistence/` — entidades JPA, repositórios Spring Data, mappers e adapters que implementam as `*RepositoryPort`.
  - `adapter/out/security/` — `BCryptPasswordEncoderAdapter` implementando `PasswordEncoderPort`.
  - `config/` — `BeanConfig` (wiring manual), `OpenApiConfig` e `DataSeeder`.

Erros padronizados em **RFC 7807 (ProblemDetail)**. Versionamento da API por URI (`/api/v1`).

Fluxo de uma requisição: `Controller → DtoMapper → UseCase (Service) → RepositoryPort → PersistenceAdapter → EntityMapper → Spring Data → Postgres`.

## Como executar (Docker)

Pré-requisitos: Docker Desktop com Compose plugin.

```bash
# 1. (Opcional) Crie um .env baseado em .env.example
cp .env.example .env

# 2. Suba app + banco
docker compose up --build

# 3. Aguarde o log "Started RestauranteApplication"
# API:          http://localhost:8080
# Swagger UI:   http://localhost:8080/swagger-ui.html
# OpenAPI JSON: http://localhost:8080/v3/api-docs

# Parar:
docker compose down
# Zerar o banco também:
docker compose down -v
```

### Executar localmente sem Docker (opcional)

```bash
docker compose up db -d        # sobe só o Postgres
mvn spring-boot:run            # roda a aplicação
```

## Testes e cobertura

```bash
# Roda todos os testes (unitários + integração) e gera o relatório JaCoCo
mvn clean test

# Roda os testes e valida a meta de 80% de cobertura de linhas
mvn clean verify

# Relatório HTML de cobertura:
# target/site/jacoco/index.html
```

- **Testes unitários** (`src/test/.../domain/model` e `.../application/service`): modelos de domínio e todos os services isolados com **Mockito**.
- **Testes de integração** (`src/test/.../integration`): sobem o contexto Spring completo com **H2** (profile `test`) e exercitam os endpoints via **MockMvc** (controllers → services → persistência → banco), incluindo cenários de sucesso e de erro (400/401/404/409). São transacionais (rollback por teste) para garantir isolamento.
- **JaCoCo**: `prepare-agent` + `report` na fase `test` e `check` (mínimo 0.80 de linhas no bundle) na fase `verify`. Classes de configuração, DTOs, entidades JPA e a classe `main` são excluídas da métrica por serem boilerplate.

## Variáveis de ambiente

| Variável            | Default                                  | Descrição                       |
|---------------------|------------------------------------------|---------------------------------|
| `POSTGRES_DB`       | `restaurante`                            | Nome do banco                   |
| `POSTGRES_USER`     | `postgres`                               | Usuário do banco                |
| `POSTGRES_PASSWORD` | `postgres`                               | Senha do banco                  |
| `DB_URL`            | `jdbc:postgresql://db:5432/restaurante`  | URL JDBC (serviço `db` do Compose) |
| `SERVER_PORT`       | `8080`                                   | Porta HTTP da aplicação         |

## Endpoints

Base path: `/api/v1`

### Tipos de Usuário

| Método | Endpoint                     | Descrição                       |
|--------|------------------------------|---------------------------------|
| POST   | `/api/v1/user-types`         | Cadastra tipo de usuário        |
| GET    | `/api/v1/user-types`         | Lista todos os tipos            |
| GET    | `/api/v1/user-types/{id}`    | Busca por ID                    |
| PUT    | `/api/v1/user-types/{id}`    | Atualiza o nome                 |
| DELETE | `/api/v1/user-types/{id}`    | Exclui tipo                     |

### Usuários

| Método | Endpoint                             | Descrição                                    |
|--------|--------------------------------------|----------------------------------------------|
| POST   | `/api/v1/users`                      | Cadastra usuário (informe `userTypeId`)      |
| GET    | `/api/v1/users`                      | Lista usuários (filtro opcional `?name=`)    |
| GET    | `/api/v1/users/{id}`                 | Busca por ID                                 |
| PUT    | `/api/v1/users/{id}`                 | Atualiza dados (não senha/tipo)              |
| PUT    | `/api/v1/users/{id}/type/{typeId}`   | **Associa um tipo de usuário existente**     |
| PATCH  | `/api/v1/users/{id}/password`        | Troca de senha (endpoint exclusivo)          |
| DELETE | `/api/v1/users/{id}`                 | Exclui usuário                               |
| POST   | `/api/v1/auth/login`                 | Valida login e senha                         |

### Restaurantes

| Método | Endpoint                        | Descrição                                            |
|--------|---------------------------------|------------------------------------------------------|
| POST   | `/api/v1/restaurants`           | Cadastra restaurante (informe `ownerId`)             |
| GET    | `/api/v1/restaurants`           | Lista (filtros opcionais `?name=` ou `?ownerId=`)    |
| GET    | `/api/v1/restaurants/{id}`      | Busca por ID                                         |
| PUT    | `/api/v1/restaurants/{id}`      | Atualiza restaurante                                 |
| DELETE | `/api/v1/restaurants/{id}`      | Exclui restaurante                                   |

### Itens do Cardápio

| Método | Endpoint                        | Descrição                                        |
|--------|---------------------------------|--------------------------------------------------|
| POST   | `/api/v1/menu-items`            | Cadastra item (informe `restaurantId`)           |
| GET    | `/api/v1/menu-items`            | Lista (filtro opcional `?restaurantId=`)         |
| GET    | `/api/v1/menu-items/{id}`       | Busca por ID                                      |
| PUT    | `/api/v1/menu-items/{id}`       | Atualiza item                                     |
| DELETE | `/api/v1/menu-items/{id}`       | Exclui item                                       |

### Exemplo de fluxo (curl)

```bash
# 1. Criar tipo de usuário (ou usar o seed "Dono de Restaurante")
TYPE_ID=$(curl -s -X POST http://localhost:8080/api/v1/user-types \
  -H "Content-Type: application/json" -d '{"name":"Dono de Restaurante"}' | jq -r .id)

# 2. Criar usuário dono
OWNER_ID=$(curl -s -X POST http://localhost:8080/api/v1/users \
  -H "Content-Type: application/json" -d '{
    "name":"Joao Dono","email":"joao@email.com","login":"joao.dono",
    "password":"senhaSegura123","userTypeId":"'"$TYPE_ID"'",
    "address":{"street":"Av. Paulista","number":"1578","complement":"Apto 21",
      "city":"Sao Paulo","state":"SP","zipCode":"01310-200"}}' | jq -r .id)

# 3. Criar restaurante
REST_ID=$(curl -s -X POST http://localhost:8080/api/v1/restaurants \
  -H "Content-Type: application/json" -d '{
    "name":"Cantina da Nona",
    "address":{"street":"Rua Boa","number":"12","complement":null,
      "city":"Sao Paulo","state":"SP","zipCode":"01000-000"},
    "cuisineType":"Italiana","openingHours":"Seg-Sex 11:00-23:00",
    "ownerId":"'"$OWNER_ID"'"}' | jq -r .id)

# 4. Criar item do cardápio
curl -X POST http://localhost:8080/api/v1/menu-items \
  -H "Content-Type: application/json" -d '{
    "restaurantId":"'"$REST_ID"'","name":"Lasanha a Bolonhesa",
    "description":"Massa artesanal com molho de tomate e carne moida",
    "price":49.90,"availableOnlyAtRestaurant":false,
    "photoPath":"/imagens/pratos/lasanha.jpg"}'
```

### Resposta de erro (RFC 7807)

```json
{
  "type": "https://restaurante-api/errors/email-conflict",
  "title": "Conflito",
  "status": 409,
  "detail": "E-mail ja cadastrado: maria@email.com",
  "timestamp": "2026-07-13T12:34:56.789Z"
}
```

## Swagger / OpenAPI

- Swagger UI: <http://localhost:8080/swagger-ui.html>
- Spec JSON: <http://localhost:8080/v3/api-docs>

Os endpoints estão agrupados por _tags_ (Tipos de Usuário, Usuários, Restaurantes, Itens do Cardápio, Autenticação) com `@Operation` e exemplos de payload.

## Coleção Postman

Arquivo: [`postman/Restaurante-API.postman_collection.json`](postman/Restaurante-API.postman_collection.json)

A coleção está organizada em pastas (Tipos de Usuário, Usuários, Restaurantes, Itens do Cardápio, Autenticação). As requisições de criação salvam automaticamente os ids em variáveis da coleção (`userTypeId`, `userId`, `ownerId`, `restaurantId`, `menuItemId`), permitindo executar o fluxo completo de ponta a ponta na ordem apresentada.

## Modelo de dados

**`user_types`**: `id` (UUID, PK), `name` (varchar 60, UNIQUE).

**`users`**: `id` (UUID, PK), `name`, `email` (UNIQUE), `login` (UNIQUE), `password` (hash BCrypt), `last_updated_at`, `user_type_id` (FK → `user_types`), + endereço embutido (`street`, `number`, `complement`, `city`, `state`, `zip_code`).

**`restaurants`**: `id` (UUID, PK), `name`, `cuisine_type`, `opening_hours`, `owner_id` (UUID → usuário), `last_updated_at`, + endereço embutido.

**`menu_items`**: `id` (UUID, PK), `restaurant_id` (UUID → restaurante), `name`, `description` (varchar 500), `price` (numeric 10,2), `available_only_at_restaurant` (boolean), `photo_path` (varchar 255), `last_updated_at`.

Associações: `users.user_type_id` é uma FK real para `user_types`. `restaurants.owner_id` e `menu_items.restaurant_id` são referências por id (validadas na camada de aplicação), mantendo os agregados desacoplados conforme a arquitetura hexagonal.

## Estrutura do projeto

```
src/main/java/br/com/fiap/restaurante/
├── RestauranteApplication.java
├── domain/
│   ├── model/      User, UserType, Restaurant, MenuItem, Address
│   ├── exception/  DomainException + subclasses (NotFound/AlreadyExists/...)
│   └── port/
│       ├── in/     *UseCase e *Command (Create/Update/Delete/Find/AssignUserType)
│       └── out/    UserRepositoryPort, UserTypeRepositoryPort,
│                   RestaurantRepositoryPort, MenuItemRepositoryPort, PasswordEncoderPort
├── application/
│   └── service/    UserService, UserTypeService, RestaurantService, MenuItemService
└── infrastructure/
    ├── adapter/
    │   ├── in/web/    v1/ (UserController, UserTypeController, RestaurantController,
    │   │              MenuItemController, AuthController), dto/, mapper/, handler/
    │   └── out/
    │       ├── persistence/   entity/, repository/, mapper/, *PersistenceAdapter
    │       └── security/      BCryptPasswordEncoderAdapter
    └── config/    BeanConfig, OpenApiConfig, DataSeeder

src/test/java/br/com/fiap/restaurante/
├── domain/model/       testes unitários dos modelos
├── application/service/ testes unitários dos services (Mockito)
└── integration/        testes de integração (MockMvc + H2)
```

## Decisões de design

- **Clean Architecture / Hexagonal**: domínio e aplicação são POJOs, livres de Spring/JPA; o wiring é feito manualmente em `BeanConfig`. Trocar o banco ou a camada web não afeta o núcleo.
- **`UserType` como entidade com CRUD** (evolução do enum da Fase 1): atende ao requisito de gerenciar tipos e associá-los a usuários. Um `DataSeeder` popula os tipos padrão na primeira execução.
- **`Address` como Value Object/Embeddable**: imutável no domínio, `@Embedded` na persistência; reutilizado por usuários e restaurantes.
- **Associação por id entre agregados** (restaurante↔dono, item↔restaurante), validada nos services — mantém baixo acoplamento e respeita fronteiras de agregado.
- **Senha com BCrypt** mesmo sem Spring Security ativo.
- **ProblemDetail (RFC 7807)** em todos os erros, inclusive validação (lista `errors` por campo).
- **Testes em duas camadas** (unitário + integração) e **JaCoCo** garantindo a meta de cobertura de 80%.
