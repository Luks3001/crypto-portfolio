# Crypto Portfolio API

API REST desenvolvida com Java e Spring Boot para gerenciamento de carteira de criptomoedas.

## Funcionalidades

- cadastro de usuários
- autenticação com JWT
- cadastro, edição e exclusão de ativos
- registro, edição e exclusão de transações de compra e venda
- atualização e exclusão do usuário autenticado
- consulta de portfólio do usuário autenticado
- cálculo de valor investido, valor atual, lucro/prejuízo e percentual de retorno
- integração com a API pública da CoinGecko para preço atual
- documentação interativa com Swagger/OpenAPI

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

### Autenticação

- `POST /auth/register`
- `POST /auth/login`

`POST /auth/register` cria o usuário e retorna apenas os dados cadastrados.

`POST /auth/login` autentica e retorna o token JWT.

### Usuário autenticado

- `PATCH /users/me`
- `DELETE /users/me`

### Ativos

- `POST /assets`
- `PATCH /assets/{id}`
- `DELETE /assets/{id}`

### Transações

- `POST /transactions?assetId={id}`
- `PATCH /transactions/{id}`
- `DELETE /transactions/{id}`

Cada transação é vinculada ao usuário autenticado no token.

### Portfólio

- `GET /portfolio/me`

Retorna os ativos do usuário autenticado com:
- símbolo
- nome
- quantidade
- preço médio de compra
- preço atual
- valor investido
- valor atual
- lucro/prejuízo
- percentual de lucro/prejuízo

## Segurança

O projeto usa:
- autenticação com JWT
- senhas criptografadas com BCrypt
- rotas protegidas com Spring Security

Rotas públicas:
- `POST /auth/register`
- `POST /auth/login`
- Swagger

Rotas protegidas:
- `GET /portfolio/me`
- `POST /assets`
- `PATCH /assets/{id}`
- `DELETE /assets/{id}`
- `POST /transactions`
- `PATCH /transactions/{id}`
- `DELETE /transactions/{id}`
- `PATCH /users/me`
- `DELETE /users/me`

## Swagger

Com a aplicação rodando, acesse:

```text
http://localhost:8080/swagger-ui.html
```

Fluxo recomendado:
1. Criar usuário em `POST /auth/register`
2. Fazer login em `POST /auth/login`
3. Copiar o token retornado
4. Clicar em `Authorize`
5. Colar apenas o JWT
6. Testar as rotas protegidas

## Como rodar localmente

### Pré-requisitos

- Java 17+
- PostgreSQL

### Configuração

O projeto usa o profile `local` por padrão:

```properties
spring.profiles.active=${SPRING_PROFILES_ACTIVE:local}
```

Crie o arquivo local `src/main/resources/application-local.properties`.

Esse arquivo é local, está no `.gitignore` e não deve ser enviado ao GitHub.

Exemplo:

```properties
spring.datasource.password=sua_senha_aqui

jwt.secret=sua_chave_base64_aqui
jwt.expiration=86400000
```

Você também pode sobrescrever via variáveis de ambiente definidas em `src/main/resources/application.properties`:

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

### Criar ativo

`POST /assets`

```json
{
  "symbol": "BTC",
  "name": "Bitcoin"
}
```

### Atualizar ativo

`PATCH /assets/1`

```json
{
  "symbol": "SOL",
  "name": "Solana"
}
```

### Criar transação

`POST /transactions?assetId=1`

Header:

```text
Authorization: Bearer SEU_TOKEN
```

Body:

```json
{
  "type": "BUY",
  "quantity": 0.5,
  "price": 62000
}
```

### Atualizar transação

`PATCH /transactions/1`

```json
{
  "assetId": 1,
  "type": "SELL",
  "quantity": 0.1,
  "price": 65000
}
```

### Atualizar usuário autenticado

`PATCH /users/me`

```json
{
  "name": "Lucas Silva"
}
```

Se o email for alterado, a resposta retorna um novo token JWT.

### Portfólio

`GET /portfolio/me`

```json
[
  {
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

Projeto desenvolvido como portfólio para demonstrar:
- construção de API REST com Spring Boot
- autenticação com JWT
- boas práticas de organização em camadas
- integração com API externa
- cálculos financeiros
- documentação com Swagger
