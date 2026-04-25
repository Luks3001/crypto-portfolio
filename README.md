# Crypto Portfolio API

API REST em Java com Spring Boot para gerenciamento de carteira de criptomoedas. O projeto permite autenticação com JWT, cadastro de ativos, registro de transações de compra e venda e consulta consolidada do portfólio do usuário autenticado.

## O que a API faz

- registra usuários e autentica com JWT
- permite cadastrar, listar, editar e excluir ativos
- permite registrar, editar e excluir transações
- calcula posição consolidada da carteira por ativo
- consulta preço atual via CoinGecko
- expõe documentação interativa com Swagger

## Stack

- Java 17
- Spring Boot 4
- Spring Web MVC
- Spring Data JPA
- Spring Security
- JWT
- PostgreSQL
- H2 para testes
- MapStruct
- Bean Validation
- Spring Cache
- Springdoc OpenAPI / Swagger UI
- Maven Wrapper

## Endpoints principais

### Públicos

- `POST /auth/register`
- `POST /auth/login`

### Protegidos

- `GET /assets`
- `POST /assets`
- `PATCH /assets/{id}`
- `DELETE /assets/{id}`
- `POST /transactions?assetId={id}`
- `PATCH /transactions/{id}`
- `DELETE /transactions/{id}`
- `GET /portfolio/me`
- `PATCH /users/me`
- `DELETE /users/me`

As rotas protegidas exigem o header:

```text
Authorization: Bearer <token>
```

## Requisitos

- Java 17 ou superior
- PostgreSQL em execução

## Como rodar localmente

### 1. Clone o repositório

```bash
git clone <url-do-repositorio>
cd crypto-portfolio
```

### 2. Configure as propriedades locais

O projeto usa o profile `local` por padrão:

```properties
spring.profiles.active=${SPRING_PROFILES_ACTIVE:local}
```

Use `src/main/resources/application-local.example.properties` como base e crie o arquivo:

```text
src/main/resources/application-local.properties
```

Exemplo mínimo:

```properties
spring.datasource.password=sua_senha_aqui

jwt.secret=sua_chave_base64_aqui
jwt.expiration=86400000

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

Esse arquivo está no `.gitignore` e não deve ser versionado.

### 3. Configure o banco de dados

Por padrão, a aplicação espera este banco:

```properties
spring.datasource.url=${DATABASE_URL:jdbc:postgresql://localhost:5433/crypto_portfolio}
spring.datasource.username=${DATABASE_USERNAME:postgres}
spring.datasource.password=${DATABASE_PASSWORD:}
```

Você pode:

- usar esses valores padrão localmente
- sobrescrever tudo com variáveis de ambiente
- manter parte da configuração no `application-local.properties`

Observação: o `application.properties` usa `spring.jpa.hibernate.ddl-auto=none`. Para desenvolvimento local, defina `spring.jpa.hibernate.ddl-auto=update` no profile local.

### 4. Gere uma chave JWT

Exemplo no PowerShell:

```powershell
$bytes = New-Object byte[] 64
[System.Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($bytes)
[Convert]::ToBase64String($bytes)
```

Use o valor gerado em `jwt.secret` ou na variável `JWT_SECRET`.

### 5. Inicie a aplicação

No Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Para gerar e executar o `.jar`:

```powershell
.\mvnw.cmd clean package
java -jar target\crypto-portfolio-0.0.1-SNAPSHOT.jar
```

## Documentação da API

Com a aplicação em execução:

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

Fluxo recomendado para testar:

1. Crie um usuário em `POST /auth/register`
2. Faça login em `POST /auth/login`
3. Copie o `token` retornado
4. Clique em `Authorize` no Swagger
5. Cole apenas o JWT
6. Teste as rotas protegidas

## Exemplos de uso

### Registrar usuário

`POST /auth/register`

```json
{
  "name": "Lucas",
  "email": "lucas@email.com",
  "password": "12345678"
}
```

### Fazer login

`POST /auth/login`

```json
{
  "email": "lucas@email.com",
  "password": "12345678"
}
```

Resposta esperada:

```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "user": {
    "id": 1,
    "name": "Lucas",
    "email": "lucas@email.com"
  }
}
```

### Criar ativo

`POST /assets`

```json
{
  "symbol": "BTC",
  "name": "Bitcoin",
  "coinGeckoId": "bitcoin"
}
```

### Criar transação

`POST /transactions?assetId=1`

```json
{
  "type": "BUY",
  "quantity": 0.5,
  "price": 62000
}
```

### Consultar portfólio

`GET /portfolio/me`

Resposta de exemplo:

```json
[
  {
    "assetId": 1,
    "symbol": "BTC",
    "name": "Bitcoin",
    "quantity": 0.5,
    "averageBuyPrice": 60000.0,
    "currentPrice": 67187.33,
    "investedValue": 30000.0,
    "currentValue": 33593.67,
    "profitLoss": 3593.67,
    "profitLossPercentage": 11.98
  }
]
```

## Integração com frontend

- as rotas protegidas exigem `Authorization: Bearer <token>`
- `GET /assets` pode ser usado para popular a lista de ativos no cliente
- a criação de transação recebe o ativo por query param: `assetId`
- ao criar ou editar um ativo, o frontend deve enviar `coinGeckoId`
- o CORS está liberado para `http://localhost:5173` e `http://127.0.0.1:5173`

## Estrutura do projeto

```text
src/main/java/com/lucas/crypto_portfolio
|-- config
|-- controller
|-- dto
|   |-- request
|   `-- response
|-- entity
|-- exception
|-- mapper
|-- repository
|-- security
|-- service
`-- validation
```

## Status

Projeto desenvolvido como portfólio para demonstrar construção de API REST com Spring Boot, autenticação com JWT, integração com API externa e organização em camadas.
