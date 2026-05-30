# System Design Document (SDD) — Carteira de Opções

## Visão Geral

Sistema API-REST para gerenciamento de carteiras de opções de ações da B3, com atualização automática de cotações via API externa (opcoes.net.br) e motor de busca de rolagens positivas.

## Stack Tecnológica

| Componente | Tecnologia |
|-----------|-----------|
| Backend | Kotlin 1.9 + Spring Boot 3.x |
| Build | Gradle 8.x (Kotlin DSL) |
| JVM | Java 21 |
| Banco de Dados | PostgreSQL 15 |
| ORM | Spring Data JPA (Hibernate) |
| Migrations | Flyway |
| Client HTTP | OpenFeign |
| Validação | Jakarta Bean Validation |
| Agendamento | Spring Scheduler |
| Testes | JUnit 5 + MockK + Spring Boot Test |

## Arquitetura

### Padrão: MVC Clássico

Escolhido por ser um domínio de CRUD com regras de negócio moderadas. A separação em camadas é suficiente para testabilidade e manutenibilidade sem a complexidade adicional de Hexagonal ou Clean Architecture.

```
┌─────────────────────────────────────────┐
│           Controller (REST)              │
│    - Validação de entrada                │
│    - Delegação para Service              │
│    - HTTP status codes                   │
└─────────────────────────────────────────┘
                    ↓
┌─────────────────────────────────────────┐
│           Service (Negócio)              │
│    - Regras de negócio                 │
│    - Orquestração                        │
│    - Transações (@Transactional)       │
└─────────────────────────────────────────┘
                    ↓
┌─────────────────────────────────────────┐
│         Repository (Persistência)        │
│    - Spring Data JPA                     │
│    - Queries e Specifications            │
└─────────────────────────────────────────┘
                    ↓
┌─────────────────────────────────────────┐
│           PostgreSQL (Banco)           │
└─────────────────────────────────────────┘
```

### Integração Externa

```
Scheduler (8h BR)
    ↓
AtualizacaoOpcaoService
    ↓
OpcoesNetClient (FeignClient)
    ↓
https://opcoes.net.br/listaopcoes/completa
```

## Modelo de Dados

### Entidades

#### Ação
```sql
CREATE TABLE acoes (
    nome VARCHAR(5) PRIMARY KEY,
    nome_completo VARCHAR(50) NOT NULL,
    data_criacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    data_atualizacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
```

#### Vencimento
```sql
CREATE TABLE vencimentos (
    id SERIAL PRIMARY KEY,
    data_vencimento DATE NOT NULL,
    tipo VARCHAR(10) NOT NULL CHECK (tipo IN ('SEMANAL', 'MENSAL')),
    status VARCHAR(10) NOT NULL CHECK (status IN ('ABERTA', 'FINALIZADA')),
    data_atualizacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
```

#### Opção
```sql
CREATE TABLE opcoes (
    nome VARCHAR(8) PRIMARY KEY,
    acao_nome VARCHAR(5) NOT NULL REFERENCES acoes(nome) ON DELETE CASCADE,
    tipo VARCHAR(4) NOT NULL CHECK (tipo IN ('CALL', 'PUT')),
    modalidade VARCHAR(10) NOT NULL CHECK (modalidade IN ('AMERICANA', 'EUROPEIA')),
    data_vencimento DATE NOT NULL,
    strike DECIMAL(10,2) NOT NULL,
    valor_premio DECIMAL(10,2) NOT NULL,
    status VARCHAR(10) NOT NULL CHECK (status IN ('ABERTA', 'VENCIDA')),
    data_expiracao DATE NOT NULL,
    data_atualizacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
```

#### Carteira
```sql
CREATE TABLE carteiras (
    id SERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL UNIQUE,
    status VARCHAR(10) NOT NULL CHECK (status IN ('ATIVA', 'INATIVA')),
    data_criacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    data_atualizacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
```

#### CarteiraOpcao
```sql
CREATE TABLE carteira_opcoes (
    id SERIAL PRIMARY KEY,
    carteira_id INTEGER NOT NULL REFERENCES carteiras(id),
    acao_nome VARCHAR(5) NOT NULL,
    opcao_nome VARCHAR(8) NOT NULL REFERENCES opcoes(nome),
    quantidade INTEGER NOT NULL CHECK (quantidade > 0 AND quantidade % 100 = 0),
    premio_recebido DECIMAL(10,2) NOT NULL CHECK (premio_recebido > 0),
    situacao VARCHAR(15) NOT NULL CHECK (situacao IN ('ABERTA', 'EXERCIDA', 'ROLADA', 'FINALIZADA')),
    data_criacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    data_atualizacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(carteira_id, opcao_nome)
);
```

## API REST

### Ações
| Método | Endpoint | Descrição |
|--------|----------|-----------|
| POST | `/api/v1/acoes` | Cadastrar ação |
| GET | `/api/v1/acoes` | Listar todas |
| GET | `/api/v1/acoes/{nome}` | Consultar específica |
| PUT | `/api/v1/acoes/{nome}` | Atualizar nome completo |
| DELETE | `/api/v1/acoes/{nome}` | Deletar (cascade) |

### Vencimentos
| Método | Endpoint | Descrição |
|--------|----------|-----------|
| POST | `/api/v1/vencimentos` | Cadastrar |
| GET | `/api/v1/vencimentos` | Listar (filtros: tipo, status) |
| GET | `/api/v1/vencimentos/{id}` | Consultar específico |
| PUT | `/api/v1/vencimentos/{id}` | Atualizar |
| DELETE | `/api/v1/vencimentos/{id}` | Deletar |

### Opções
| Método | Endpoint | Descrição |
|--------|----------|-----------|
| POST | `/api/v1/opcoes` | Cadastrar uma |
| POST | `/api/v1/opcoes/lote` | Cadastrar lista |
| GET | `/api/v1/opcoes/{nome}` | Consultar específica |
| GET | `/api/v1/opcoes` | Listar (filtros: acao, vencimentos) |
| PUT | `/api/v1/opcoes/{nome}` | Atualizar |

### Carteiras
| Método | Endpoint | Descrição |
|--------|----------|-----------|
| POST | `/api/v1/carteiras` | Criar |
| GET | `/api/v1/carteiras/{id}` | Consultar |
| PUT | `/api/v1/carteiras/{id}` | Atualizar nome |
| DELETE | `/api/v1/carteiras/{id}` | Deletar (soft) |

### CarteiraOpcao
| Método | Endpoint | Descrição |
|--------|----------|-----------|
| POST | `/api/v1/carteiras/{id}/opcoes` | Inserir opção |
| PUT | `/api/v1/carteiras/{id}/opcoes/{opcaoNome}` | Editar |

### Rolagem
| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/api/v1/rolagem` | Buscar rolagens (params: opcao, vencimentos) |

## Jobs Agendados

| Job | Frequência | Descrição |
|-----|-----------|-----------|
| AtualizacaoOpcaoJob | Diário, 8h BRT | Atualiza cotações via opcoes.net.br |

## Integrações Externas

### opcoes.net.br
- **Client**: `OpcoesNetClient` (FeignClient)
- **URL**: `https://opcoes.net.br/listaopcoes/completa`
- **Fallback**: Log de erro, job continua com próxima ação
- **Resilience**: Sem circuit breaker (API simples, job batch)

## Variáveis de Ambiente

| Variável | Descrição | Obrigatório |
|----------|-----------|-------------|
| `SPRING_DATASOURCE_URL` | JDBC URL | Sim |
| `SPRING_DATASOURCE_USERNAME` | DB user | Sim |
| `SPRING_DATASOURCE_PASSWORD` | DB password | Sim |
| `OPCOES_NET_URL` | Base URL API | Não (default: https://opcoes.net.br) |

## Docker

- `Dockerfile`: Multi-stage build, Java 21 JRE
- `docker-compose.yml`: App + PostgreSQL
- Health check: `/actuator/health`

## Decisões Arquiteturais

### ADR-001: MVC Clássico vs Hexagonal
**Decisão**: MVC Clássico
**Contexto**: Domínio de CRUD com regras moderadas. Não há múltiplas integrações complexas nem necessidade de independência de framework.
**Consequências**: 
- Positivas: Simplicidade, velocidade de desenvolvimento, time pequeno
- Negativas: Menor testabilidade de isolamento, acoplamento com Spring

### ADR-002: FeignClient para API Externa
**Decisão**: OpenFeign
**Contexto**: Integração simples com API REST externa. FeignClient oferece declaratividade, fallback e integração com Spring Cloud.
**Consequências**:
- Positivas: Código declarativo, fácil testar com mocks, fallback nativo
- Negativas: Dependência do ecossistema Spring Cloud

### ADR-003: Spring Scheduler vs Quartz
**Decisão**: Spring Scheduler
**Contexto**: Apenas 1 job diário simples. Não há necessidade de cluster, persistência de estado ou complexidade de agendamento.
**Consequências**:
- Positivas: Simplicidade, zero configuração extra
- Negativas: Não suporta cluster nativo (não necessário para este caso)
