# Convenções Compartilhadas — Kotlin + Spring Boot

## Idioma
- **Código**: Português (BR) para nomes de variáveis, funções, classes, comentários
- **Commits**: Português (BR), formato convencional
- **PRs**: Português (BR)
- **Documentação**: Português (BR)
- **Exceção**: APIs externas, bibliotecas de terceiros, protocolos e annotations Spring mantêm nomes originais

## Commits (Conventional Commits)
```
<type>: <descrição em português>

[corpo opcional]

[footer opcional]
```

### Tipos
| Tipo | Quando usar |
|------|-------------|
| `feat` | Nova funcionalidade (`.kt`, `.yml`) |
| `fix` | Correção de bug |
| `docs` | Documentação apenas (README, SDD, specs) |
| `style` | Formatação Kotlin, imports, etc. |
| `refactor` | Refatoração sem mudança de comportamento |
| `test` | Adição/alteração de testes `.kt` |
| `chore` | Build, dependências Gradle, CI, etc. |

### Exemplos
```
feat: adiciona endpoint de notificacao por Telegram
fix: corrige NPE no servico de login quando email nulo
docs: atualiza README com instrucoes Docker
chore: adiciona dependencia spring-kafka no build.gradle.kts
```

## Código Kotlin
- **Nomes**: `camelCase` para variáveis/funções, `PascalCase` para classes, `kebab-case` para arquivos `.kt`
- **Data classes**: Sempre `val` nos parâmetros. Nunca `var` em DTOs/VOs
- **Null-safety**: Proibido `!!`. Use `?.let`, `?: throw`, `?: return`, `requireNotNull()`
- **Injeção**: Construtor com `val`, nunca `@Autowired` em campo ou `lateinit var` em Services
- **Funções**: Máximo 20 linhas. Decomposição com `private fun`
- **Coleções**: Prefira `map`, `filter`, `fold`, `groupBy` ao invés de `for`
- **Coroutines**: Use `suspend` para I/O. Nunca bloqueie `Dispatchers.IO` sem necessidade
- **Comentários**: Apenas quando a lógica não é autoexplicativa. Prefira nomes claros em português

## Spring Boot
- **Controllers**: `@RestController`, `@RequestMapping`, `@Valid`. Apenas validação e delegação
- **Services**: `@Service`, `@Transactional` quando necessário. Stateless
- **Repositories**: `@Repository`, `JpaRepository`. Apenas queries
- **Entities**: `@Entity`. Nunca expor diretamente na API. Usar DTOs
- **Config**: `@Configuration`, `@Bean`. Profiles em `application-{profile}.properties`
- **Segurança**: `SecurityFilterChain` com `authorizeHttpRequests`

## Gradle (Kotlin DSL)
- `build.gradle.kts` obrigatório (não `build.gradle` Groovy)
- Plugins: `kotlin("jvm")`, `kotlin("plugin.spring")`, `id("org.springframework.boot")`, `id("io.spring.dependency-management")`
- Versões: Definidas no `plugins { }` block, não hardcoded em strings
- Dependências: `implementation()`, `testImplementation()`, `runtimeOnly()`

## Branches
```
feature/{featureName}
fix/{descricao}
hotfix/{descricao}
```

## Variáveis de Ambiente
- Sempre documentar em README.md
- Nunca commitar valores reais
- Usar `application.properties` com placeholders: `${VARIAVEL:default}`
- Fornecer `.env.example` ou `application-local.yml.example`


## README.md — Padrão Obrigatório

Todo projeto deve ter `README.md` na raiz com:

### 1. Como Rodar Localmente
- Pré-requisitos (Java 21, Gradle 8.x, Docker opcional)
- Opção 1: Com Docker (`docker-compose up -d`, `./gradlew bootRun`)
- Opção 2: Sem Docker (`./gradlew bootRun --args='--spring.profiles.active=local'`)
- Validação: `curl http://localhost:8080/actuator/health`, `./gradlew test`

### 2. Variáveis de Ambiente
Tabela com: nome, obrigatória, descrição, valor padrão, exemplo

### 3. Perfis Spring Boot
| Perfil | Arquivo | Uso |
|--------|---------|-----|
| `local` | `application-local.properties` | Desenvolvimento |
| `test` | `application-test.properties` | Testes |
| `docker` | `application-docker.properties` | Docker Compose |
| `prod` | `application-prod.properties` | Produção |

### 4. Comandos Úteis
```bash
./gradlew bootRun              # Rodar aplicação
./gradlew test                 # Rodar testes
./gradlew bootJar              # Gerar JAR
./gradlew ktlintCheck          # Verificar lint
./gradlew detekt               # Análise estática
./gradlew jacocoTestReport     # Cobertura de testes
```

### 5. Arquitetura
- Padrão usado: [MVC | Hexagonal | Clean Arch]
- Estrutura de pacotes (1 parágrafo ou diagrama)
