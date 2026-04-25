# Crypto Portfolio API

API REST em Java com Spring Boot para gerenciamento de carteira de criptomoedas.

## Funcionalidades

- cadastro de usuarios
- autenticacao com JWT
- cadastro, listagem, edicao e exclusao de ativos
- registro, edicao e exclusao de transacoes de compra e venda
- atualizacao e exclusao do usuario autenticado
- consulta de portfolio do usuario autenticado
- calculo de valor investido, valor atual, lucro/prejuizo e percentual de retorno
- integracao com a API publica da CoinGecko para preco atual
- documentacao interativa com Swagger/OpenAPI

## Tecnologias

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
- Maven

## Endpoints

### Autenticacao

- `POST /auth/register`
- `POST /auth/login`

### Usuario autenticado

- `PATCH /users/me`
- `DELETE /users/me`

### Ativos

- `GET /assets`
- `POST /assets`
- `PATCH /assets/{id}`
- `DELETE /assets/{id}`

### Transacoes

- `POST /transactions?assetId={id}`
- `PATCH /transactions/{id}`
- `DELETE /transactions/{id}`

Cada transacao e vinculada ao usuario autenticado no token.

### Portfolio

- `GET /portfolio/me`

## Seguranca

O projeto usa:

- autenticacao com JWT
- senhas criptografadas com BCrypt
- rotas protegidas com Spring Security
- sessao stateless
- CORS liberado apenas para `http://localhost:5173` e `http://127.0.0.1:5173`

Rotas publicas:

- `POST /auth/register`
- `POST /auth/login`
- Swagger

Rotas protegidas:

- `GET /assets`
- `POST /assets`
- `PATCH /assets/{id}`
- `DELETE /assets/{id}`
- `GET /portfolio/me`
- `POST /transactions?assetId={id}`
- `PATCH /transactions/{id}`
- `DELETE /transactions/{id}`
- `PATCH /users/me`
- `DELETE /users/me`

## Swagger

Com a aplicacao rodando:

```text
http://localhost:8080/swagger-ui.html
```

Fluxo recomendado:

1. Criar usuario em `POST /auth/register`
2. Fazer login em `POST /auth/login`
3. Copiar o token retornado
4. Clicar em `Authorize`
5. Colar apenas o JWT
6. Testar as rotas protegidas

## Como rodar localmente

### Pre-requisitos

- Java 17+
- PostgreSQL

### Configuracao

O projeto usa o profile `local` por padrao:

```properties
spring.profiles.active=${SPRING_PROFILES_ACTIVE:local}
```

Crie o arquivo local `src/main/resources/application-local.properties`.

Esse arquivo e local, esta no `.gitignore` e nao deve ser enviado ao GitHub.

Use como base o arquivo `src/main/resources/application-local.example.properties`.

Exemplo:

```properties
spring.datasource.password=sua_senha_aqui

jwt.secret=sua_chave_base64_aqui
jwt.expiration=86400000

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

Voce tambem pode sobrescrever via variaveis de ambiente definidas em `src/main/resources/application.properties`:

```properties
spring.datasource.url=${DATABASE_URL:jdbc:postgresql://localhost:5433/crypto_portfolio}
spring.datasource.username=${DATABASE_USERNAME:postgres}
spring.datasource.password=${DATABASE_PASSWORD:}

jwt.secret=${JWT_SECRET}
jwt.expiration=${JWT_EXPIRATION:86400000}
```

### Gerar `jwt.secret`

No PowerShell:

```powershell
$bytes = New-Object byte[] 64
[System.Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($bytes)
[Convert]::ToBase64String($bytes)
```

### Banco de dados

O arquivo base usa:

```properties
spring.jpa.hibernate.ddl-auto=none
```

Para desenvolvimento local, use `spring.jpa.hibernate.ddl-auto=update` no seu `application-local.properties`.

### Executar

No Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Ou gerar o `.jar`:

```powershell
.\mvnw.cmd clean package
java -jar target\crypto-portfolio-0.0.1-SNAPSHOT.jar
```

## Integracao com frontend

- todas as rotas protegidas exigem `Authorization: Bearer <token>`
- `GET /assets` deve ser usado para popular o select de ativos no frontend
- o valor enviado na criacao da transacao continua sendo `assetId`
- o frontend deve enviar `coinGeckoId` ao criar ou editar ativos

Exemplo de header autenticado:

```text
Authorization: Bearer SEU_TOKEN
```

## Exemplos

### Registro

`POST /auth/register`

```json
{
  "name": "Lucas",
  "email": "lucas@email.com",
  "password": "12345678"
}
```

Resposta:

```json
{
  "id": 1,
  "name": "Lucas",
  "email": "lucas@email.com"
}
```

### Login

`POST /auth/login`

```json
{
  "email": "lucas@email.com",
  "password": "12345678"
}
```

Resposta:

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

### Listar ativos

`GET /assets`

Resposta:

```json
[
  {
    "id": 1,
    "symbol": "BTC",
    "name": "Bitcoin",
    "coinGeckoId": "bitcoin"
  }
]
```

### Criar ativo

`POST /assets`

```json
{
  "symbol": "DOGE",
  "name": "Dogecoin",
  "coinGeckoId": "dogecoin"
}
```

### Atualizar ativo

`PATCH /assets/1`

```json
{
  "symbol": "SOL",
  "name": "Solana",
  "coinGeckoId": "solana"
}
```

### Criar transacao

`POST /transactions?assetId=1`

Body:

```json
{
  "type": "BUY",
  "quantity": 0.5,
  "price": 62000
}
```

### Atualizar transacao

`PATCH /transactions/1`

```json
{
  "assetId": 1,
  "type": "SELL",
  "quantity": 0.1,
  "price": 65000
}
```

### Atualizar usuario autenticado

`PATCH /users/me`

```json
{
  "name": "Lucas Silva"
}
```

Se o email for alterado, a resposta retorna um novo token JWT.

### Portfolio

`GET /portfolio/me`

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

Projeto desenvolvido como portfolio para demonstrar:

- construcao de API REST com Spring Boot
- autenticacao com JWT
- boas praticas de organizacao em camadas
- integracao com API externa
- calculos financeiros
- documentacao com Swagger
