# Spec: {featureName}

## Contexto
[1-2 parágrafos sobre o problema e o objetivo]

## Requisitos Funcionais
1. [RF01] - [Descrição clara e mensurável]
2. [RF02] - [Descrição clara e mensurável]

## Requisitos Não-Funcionais
1. [RNF01] - [Performance, segurança, etc.]

## Critérios de Aceite
- [ ] [CA01] [Critério 1 - mensurável]
  - Cenário Gherkin (se fluxo de usuário):
    ```gherkin
    Dado que [contexto]
    Quando [ação]
    Então [resultado esperado]
    ```
- [ ] [CA02] [Critério 2 - mensurável]
  - Cenário Gherkin (se fluxo de usuário):
    ```gherkin
    Dado que [contexto]
    Quando [ação]
    Então [resultado esperado]
    E [resultado adicional]
    ```


## Fora do Escopo
- [Item que NÃO será entregue nesta PR]

## Tarefas Atômicas

> **Regra**: Cada task = 1 PR de no máximo 300 linhas de diff, reviewável em 15 minutos.

### Task 1: [Título] — Setup/Contrato/Entidade
- [ ] [TASK-01] [Título] — [Arquivo(s) .kt, critério de done claro]
  - **Dependências**: Nenhuma (ou listar)
  - **Arquivos**: `path/Entity.kt`, `path/Dto.kt`, `path/Repository.kt`
  - **Testes**: `path/EntityTest.kt` (unitário), `path/RepositoryIT.kt` (integração)
  - **Critério de done**: [Mensurável — ex: "Entidade persiste no banco com todos os campos obrigatórios"]
  - **Tamanho estimado**: [XS | S | M] — [X linhas de diff estimadas]

### Task 2: [Título] — Client/Integração Externa
- [ ] [TASK-02] [Título] — [Arquivo(s) .kt, critério de done claro]
  - **Dependências**: [TASK-01] ou Nenhuma
  - **Arquivos**: `path/Client.kt` (FeignClient), `path/FallbackFactory.kt`
  - **Testes**: `path/ClientTest.kt` (MockK)
  - **Critério de done**: [Mensurável]
  - **Tamanho estimado**: [XS | S | M]

### Task 3: [Título] — Service/UseCase (Regra de Negócio)
- [ ] [TASK-03] [Título] — [Arquivo(s) .kt, critério de done claro]
  - **Dependências**: [TASK-01, TASK-02]
  - **Arquivos**: `path/Service.kt` (interface), `path/ServiceImpl.kt`
  - **Testes**: `path/ServiceTest.kt` (unitário com MockK)
  - **Critério de done**: [Mensurável]
  - **Tamanho estimado**: [XS | S | M]

### Task 4: [Título] — Controller/API
- [ ] [TASK-04] [Título] — [Arquivo(s) .kt, critério de done claro]
  - **Dependências**: [TASK-03]
  - **Arquivos**: `path/Controller.kt`
  - **Testes**: `path/ControllerIT.kt` (@WebMvcTest), `path/ControllerE2E.kt` (Cucumber)
  - **Critério de done**: [Mensurável]
  - **Tamanho estimado**: [XS | S | M]

### Task 5: [Título] — Config/Infra
- [ ] [TASK-05] [Título] — [Arquivo(s), critério de done claro]
  - **Dependências**: Nenhuma
  - **Arquivos**: `application.properties`, `build.gradle.kts`, `Dockerfile` (se Grande)
  - **Testes**: Validação manual (`./gradlew bootRun`)
  - **Critério de done**: [Mensurável]
  - **Tamanho estimado**: [XS | S | M]

## Dependências entre Tasks
```
[TASK-01] ──┐
             ├──→ [TASK-03] ──→ [TASK-04]
[TASK-02] ──┘

[TASK-05] ──→ (independente)
```

## Riscos e Dependências
- [Risco] -> [Mitigação]

## Matriz de Rastreabilidade
| Requisito | Tasks | Arquivos | Testes |
|-----------|-------|----------|--------|
| RF01 | TASK-01 | `path/Feature.kt` | `path/FeatureTest.kt` |

## Complexidade: {Pequena|Média|Grande}
## Próximo Skill: {tech-lead | senior-dev}
