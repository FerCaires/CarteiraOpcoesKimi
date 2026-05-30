# Codebase — Tecnologia

## Stack

| Camada | Tecnologia | Versão |
|--------|-----------|--------|
| Linguagem | Kotlin | 1.9+ |
| Build | Gradle (Kotlin DSL) | 8.x |
| Framework | Spring Boot | 3.x |
| JVM | Java | 21 |
| Persistência | Spring Data JPA (Hibernate) | 3.x |
| Banco de Dados | PostgreSQL | 15+ |
| Migrations | Flyway | 10+ |
| Client HTTP | OpenFeign | 4.x |
| Testes | JUnit 5, MockK, Spring Boot Test | 5.x |
| Validação | Jakarta Bean Validation | 3.x |
| Agendamento | Spring Scheduler | 3.x |
| Observabilidade | Spring Boot Actuator | 3.x |

## Estrutura de Pacotes (MVC Clássico)

```
src/main/kotlin/com/carteiraopcoes/
├── CarteiraOpcoesApplication.kt
├── config/                    # Configurações Spring, beans, profiles
├── controller/                # @RestController — endpoints REST
├── service/                   # @Service — lógica de negócio
├── repository/                # @Repository — Spring Data JPA
├── model/
│   ├── entity/                # @Entity — entidades JPA
│   └── dto/                   # data classes para request/response
├── exception/                 # Exceções customizadas e @ControllerAdvice
├── client/                    # @FeignClient — integração com opcoes.net.br
├── scheduler/                 # @Scheduled — jobs agendados
└── mapper/                    # Conversão Entity ↔ DTO (funções estáticas ou MapStruct)
```

## Padrões de Camada

### Controller
- Apenas validação de entrada (`@Valid`), delegação para service e retorno HTTP
- Nunca lógica de negócio
- Path params para identificadores, query params para filtros
- ResponseEntity com status semânticos (201, 200, 400, 404, 409)

### Service
- Stateless, `@Transactional` quando necessário
- Interface + Implementação (`OpcaoService` / `OpcaoServiceImpl`)
- Injeta interfaces, nunca implementações
- Kotlin idiomático: `?.let`, `?: throw`, `require()`, `check()`
- Nunca usar `!!`

### Repository
- Apenas interfaces estendendo `JpaRepository`
- Queries complexas via `@Query` ou `JpaSpecificationExecutor`
- Lógica de negócio NÃO vai aqui

### Entity
- `data class` com `@Entity`
- Campos `val` quando possível, `var` apenas quando necessário para JPA
- Relacionamentos: `@ManyToOne` (lazy), `@OneToMany` (cascade quando necessário)
- Nunca expor diretamente — sempre converter para DTO

### DTO
- `data class` com `val`
- `Request` suffix para entrada, `Response` suffix para saída
- Jakarta Validation annotations (`@NotBlank`, `@Size`, `@Min`, etc.)
- Conversão via funções de extensão ou MapStruct

### Client HTTP (FeignClient)
- Interface com `@FeignClient`
- `fallbackFactory` obrigatório
- DTOs de request/response isolados no pacote `client`

## Configurações de Profiles

| Profile | Uso | Arquivo |
|---------|-----|---------|
| `default` | Configurações base | `application.properties` |
| `local` | Desenvolvimento local | `application-local.properties` |
| `test` | Testes de integração | `application-test.properties` |
| `docker` | Docker Compose | `application-docker.properties` |

## Variáveis de Ambiente Principais

| Variável | Descrição | Exemplo |
|----------|-----------|---------|
| `SPRING_DATASOURCE_URL` | URL JDBC do PostgreSQL | `jdbc:postgresql://localhost:5432/carteiraopcoes` |
| `SPRING_DATASOURCE_USERNAME` | Usuário do banco | `carteira` |
| `SPRING_DATASOURCE_PASSWORD` | Senha do banco | `secret` |
| `OPCOES_NET_URL` | URL base da API opcoes.net.br | `https://opcoes.net.br` |

## Dependências Gradle Principais

```kotlin
implementation("org.springframework.boot:spring-boot-starter-web")
implementation("org.springframework.boot:spring-boot-starter-data-jpa")
implementation("org.springframework.boot:spring-boot-starter-validation")
implementation("org.springframework.boot:spring-boot-starter-actuator")
implementation("org.springframework.cloud:spring-cloud-starter-openfeign")
implementation("org.flywaydb:flyway-core")
implementation("org.postgresql:postgresql")
implementation("com.fasterxml.jackson.module:jackson-module-kotlin")
implementation("org.jetbrains.kotlin:kotlin-reflect")

testImplementation("org.springframework.boot:spring-boot-starter-test")
testImplementation("io.mockk:mockk")
testImplementation("com.ninja-squad:springmockk")
```

## Docker

- `Dockerfile` multi-stage build (Java 21 JRE)
- `docker-compose.yml` com app + PostgreSQL
- Health check no actuator `/actuator/health`
- Profile `docker` para configurações de container

## Convenções de Código

- Idioma: Português (BR) para nomes de classes, métodos, variáveis e mensagens de erro
- Nomenclatura: `PascalCase` para classes, `camelCase` para métodos/variáveis, `SCREAMING_SNAKE_CASE` para constantes
- Pacotes: `com.carteiraopcoes.{camada}`
- Testes: `{Classe}Test.kt` para unitários, `{Classe}IT.kt` para integração
