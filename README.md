# Carteira de Opções

Sistema para gerenciamento de carteiras de opções de ações da B3, com atualização automática de cotações via API externa (opcoes.net.br) e busca de rolagens positivas.

## Como Rodar Localmente

### Pré-requisitos
- Java 21
- Gradle 8.x (ou `./gradlew`)
- Docker e Docker Compose (opcional, para PostgreSQL)

### Opção 1: Com Docker (recomendado)

```bash
# 1. Subir dependências (PostgreSQL)
docker-compose up -d postgres

# 2. Rodar a aplicação
./gradlew bootRun --args='--spring.profiles.active=local'
```

### Opção 2: Sem Docker

```bash
# 1. Configurar banco PostgreSQL local
# Criar banco "carteiraopcoes" com usuário "carteira" e senha "secret"

# 2. Rodar a aplicação
./gradlew bootRun --args='--spring.profiles.active=local'
```

### Validação
- Health check: `curl http://localhost:8080/actuator/health`
- Testes: `./gradlew test`

### Perfis disponíveis
| Perfil | Uso | Arquivo |
|--------|-----|---------|
| `default` | Configurações base | `application.properties` |
| `local` | Desenvolvimento local | `application-local.properties` |
| `test` | Testes de integração | `application-test.properties` |
| `docker` | Docker Compose | `application-docker.properties` |

## Variáveis de Ambiente
| Variável | Obrigatória | Descrição | Padrão |
|----------|-------------|-----------|--------|
| `SPRING_DATASOURCE_URL` | Sim | JDBC URL | `jdbc:postgresql://localhost:5432/carteiraopcoes` |
| `SPRING_DATASOURCE_USERNAME` | Sim | DB user | `carteira` |
| `SPRING_DATASOURCE_PASSWORD` | Sim | DB password | `secret` |
| `OPCOES_NET_URL` | Não | URL base API opcoes.net.br | `https://opcoes.net.br` |

## API Endpoints

### Ações
- `POST /api/v1/acoes` — Cadastrar ação
- `GET /api/v1/acoes` — Listar todas
- `GET /api/v1/acoes/{nome}` — Consultar específica
- `PUT /api/v1/acoes/{nome}` — Atualizar nome completo
- `DELETE /api/v1/acoes/{nome}` — Deletar (cascade)

### Vencimentos
- `POST /api/v1/vencimentos` — Cadastrar
- `GET /api/v1/vencimentos` — Listar (filtros: tipo, status)
- `GET /api/v1/vencimentos/{id}` — Consultar específico
- `PUT /api/v1/vencimentos/{id}` — Atualizar
- `DELETE /api/v1/vencimentos/{id}` — Deletar

### Opções
- `POST /api/v1/opcoes` — Cadastrar uma
- `POST /api/v1/opcoes/lote` — Cadastrar lista
- `GET /api/v1/opcoes/{nome}` — Consultar específica
- `GET /api/v1/opcoes` — Listar (filtros: acao, vencimentos)
- `PUT /api/v1/opcoes/{nome}` — Atualizar

### Carteiras
- `POST /api/v1/carteiras` — Criar
- `GET /api/v1/carteiras/{id}` — Consultar
- `PUT /api/v1/carteiras/{id}` — Atualizar nome
- `DELETE /api/v1/carteiras/{id}` — Deletar (soft)

### CarteiraOpcao
- `POST /api/v1/carteiras/{id}/opcoes` — Inserir opção
- `PUT /api/v1/carteiras/{id}/opcoes/{opcaoNome}` — Editar

### Rolagem
- `GET /api/v1/rolagem?opcao={nome}&vencimentos={data1,data2}` — Buscar rolagens

## Jobs Agendados
- **Atualização de cotações**: Diário às 8h (timezone Brasil) via `AtualizacaoOpcaoService`

## Stack
- Kotlin 1.9 + Spring Boot 3.x
- PostgreSQL + Flyway
- OpenFeign (API externa)
- JUnit 5 + MockK
