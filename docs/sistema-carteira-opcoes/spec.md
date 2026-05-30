# Feature: Sistema de Carteira de Opções

## Contexto e Objetivo

O sistema permite que investidores gerenciem carteiras de opções de ações e identifiquem as melhores rolagens positivas para rentabilizar sua carteira. Uma opção é um derivativo que concede direito de compra (CALL) ou venda (PUT) de uma ação por um valor (strike) em uma data (vencimento). A rolagem é a técnica de postergar a obrigação de uma opção recomprando-a e vendendo para um vencimento posterior. Rolagem positiva ocorre quando o prêmio da nova opção é maior que o custo de recompra da atual.

O objetivo é entregar um sistema completo com cadastro de opções, carteiras, ações, vencimentos, atualização automática de cotações via API externa (opcoes.net.br) e motor de busca de rolagem.

## Requisitos Funcionais

### RF01 — Cadastro de Opções
1. Cadastrar uma opção com campos: Nome, Ação, Tipo (CALL/PUT), Modalidade (Americana/Europeia), Data de Vencimento, Strike, Status (Aberta/Vencida), Data Expiração (TTL).
2. Validar campos obrigatórios.
3. Validar nome da opção entre 6 e 8 caracteres.
4. Validar nome da ação entre 5 e 6 caracteres.
5. Validar tipo somente CALL ou PUT.
6. Se data de vencimento < data atual, status = Vencida.
7. Validar strike > 0.
8. Validar status somente Aberta ou Vencida.
9. Se TTL não informado, preencher com data atual + 3 meses.
10. Validar modalidade somente Americana ou Europeia.
11. Cadastrar lista de opções com relatório de sucesso/erro.
12. Editar opção (Vencimento, Strike, Status, Origem Dado, Data Expiração).
13. Consultar opção por nome.
14. Consultar lista de opções por Ação e/ou lista de até 3 vencimentos.

### RF02 — Criação de Carteira de Opções
1. Criar carteira com: Id Carteira, Nome, Status (Ativa/Inativa).
2. Validar nome único.
3. Editar nome da carteira (validar unicidade).
4. Deletar carteira (soft delete — status Inativa).
5. Recuperar informações da carteira.

### RF03 — Inserção de Opção na Carteira
1. Cadastrar opção na carteira com: Id Carteira, Nome Ação, Nome Opção, Quantidade, Prêmio Recebido, Situação (Aberta/Exercida/Rolada/Finalizada).
2. Validar carteira existente e ativa.
3. Validar opção existente.
4. Validar opção não duplicada na carteira.
5. Validar quantidade > 0 e múltiplo de 100.
6. Se opção vencida e situação = Aberta, exigir Finalizada, Rolada ou Exercida.
7. Validar ação existente e correspondente à opção.
8. Validar prêmio recebido > 0.
9. Editar registro de opção na carteira.

### RF04 — Rotas de Consulta
1. Recuperar opção específica por nome (path param).
2. Recuperar lista de opções filtrada por Ação e/ou Vencimento.
3. Exigir pelo menos um filtro.
4. Aplicar múltiplos filtros quando informados.

### RF05 — Atualização da Entidade Opções (Campo Prêmio)
1. Incluir campo Valor Prêmio na entidade opções.
2. Validar prêmio obrigatório e > 0 no cadastro.
3. Validar prêmio obrigatório e > 0 na atualização.

### RF06 — Cadastro de Ações
1. Cadastrar ação com: Nome Ação, Nome Completo, Data Criação, Data Atualização.
2. Validar nome (5 caracteres), nome completo (4-50 caracteres), valor atual obrigatório.
3. Preencher datas automaticamente.
4. Consultar todas as ações.
5. Consultar ação específica.
6. Atualizar nome completo (4-25 caracteres).
7. Constraint: ação deve existir para cadastro de opção.
8. Deletar ação com cascade delete nas opções relacionadas.

### RF07 — Cadastro de Vencimentos
1. CRUD de vencimentos com: Id, Data Vencimento, Tipo (Semanal/Mensal), Status (Aberta/Finalizada), Data Atualização.
2. Validar data futura.
3. Validar tipo Semanal ou Mensal.
4. Consulta default: 10 primeiros ativos em ordem crescente de data.
5. Validar tipo e status obrigatórios e válidos na atualização.

### RF08 — Atualização das Opções via opcoes.net.br
1. Job diário às 8h (timezone Brasil).
2. Recuperar próximos 3 vencimentos.
3. Recuperar ações listadas.
4. Chamar API opcoes.net.br e mapear campos:
   - cotacoesOpcoes[i][0] = Nome Opção (split por underscore, primeira parte)
   - cotacoesOpcoes[i][2] = Tipo (CALL/PUT)
   - cotacoesOpcoes[i][3] = Modalidade (A=Americana, E=Europeia)
   - cotacoesOpcoes[i][5] = Strike
   - cotacoesOpcoes[i][8] = Valor Prêmio
5. Atualizar banco de dados.
6. Gerar relatório de recuperadas, atualizadas e não atualizadas.
7. Se opção não existir, cadastrar automaticamente.
8. Se strike ou prêmio = 0, usar default 0.01.

### RF09 — Ajuste no VencimentosController
1. Validar filtro tipo = MENSAL ou SEMANAL.
2. Validar filtro status = ABERTA ou FINALIZADA.

### RF10 — Ajuste no AtualizacaoOpcaoService
1. Cadastrar opção automaticamente se não existir na base.
2. Atualizar opção se existir.

### RF11 — Buscar Rolagem
1. Consultar melhores rolagens para uma opção informada + vencimentos desejados.
2. Consultar opção informada.
3. Consultar opções da mesma ação para os vencimentos informados.
4. Calcular delta prêmio = prêmio opção analisada - prêmio opção informada.
5. Calcular delta strike = strike opção analisada - strike opção informada.
6. Retornar lista ordenada decrescente por delta prêmio com:
   - Opção informada, strike, vencimento
   - Opção analisada, strike, vencimento
   - Delta prêmio, delta strike
   - Tipo Rolagem: Positiva com redução de strike / Positiva com aumento de strike / Negativa
7. Validar opção obrigatória.
8. Se vencimentos não informados, usar próximos 3 vencimentos.
9. Classificar tipo de rolagem:
   - delta prêmio < 0 e delta strike < 0 = Negativa
   - delta prêmio > 0 e delta strike < 0 = Positiva com redução de strike
   - delta prêmio > 0 e delta strike > 0 = Positiva com aumento de strike

### RF12 — Ajustes na Atualização e Busca por Rolagem
1. Mapear strike índice 5 e prêmio índice 8 da API.
2. Default 0.01 se strike ou prêmio zero.
3. Analisar rolagem somente entre opções do mesmo tipo (CALL com CALL, PUT com PUT).

## Requisitos Não-Funcionais

1. **RNF01 — Persistência**: PostgreSQL como banco de dados relacional.
2. **RNF02 — API REST**: Endpoints RESTful com JSON.
3. **RNF03 — Agendamento**: Spring Scheduler para job diário de atualização.
4. **RNF04 — Timezone**: Todas as datas/horários no timezone America/Sao_Paulo.
5. **RNF05 — Validação**: Bean Validation (Jakarta) para validações de entrada.
6. **RNF06 — Testes**: Cobertura mínima de 80% com testes unitários e de integração.
7. **RNF07 — Idioma**: Mensagens de erro em português (BR).

## Critérios de Aceite

### CA01 — Cadastro de opção válida
```gherkin
Dado que o usuário informa uma opção com nome "PETRG35", ação "PETR4", tipo "CALL", modalidade "Americana", vencimento "2026-12-18", strike "35.00", status "Aberta"
Quando o sistema processa o cadastro
Então a opção deve ser persistida com sucesso
E o campo TTL deve ser preenchido com a data atual + 3 meses
```

### CA02 — Validação de nome da opção
```gherkin
Dado que o usuário informa uma opção com nome "PETR"
Quando o sistema valida o cadastro
Então deve retornar erro informando que o nome deve ter entre 6 e 8 caracteres
```

### CA03 — Cadastro de carteira
```gherkin
Dado que o usuário informa o nome "Minha Carteira" para uma nova carteira
E não existe outra carteira com esse nome
Quando o sistema processa a criação
Então a carteira deve ser criada com status "Ativa"
```

### CA04 — Inserção de opção na carteira
```gherkin
Dado que existe uma carteira ativa com id "1"
E existe uma opção "PETRG35" para a ação "PETR4"
Quando o usuário insere a opção na carteira com quantidade "100" e prêmio "1.50"
Então o registro deve ser criado com situação "Aberta"
```

### CA05 — Busca de rolagem
```gherkin
Dado que existe uma opção "PETRG35" do tipo "CALL" para "PETR4" com prêmio "1.50" e strike "35.00"
E existem opções futuras para os próximos vencimentos
Quando o usuário solicita a busca de rolagem para a opção "PETRG35"
Então o sistema deve retornar uma lista ordenada decrescente pelo delta do prêmio
E cada item deve conter o tipo de rolagem calculado
```

### CA06 — Atualização diária via opcoes.net.br
```gherkin
Dado que o job de atualização está configurado para executar às 8h
Quando o job é executado
Então o sistema deve chamar a API do opcoes.net.br para cada ação listada
E atualizar os valores de strike e prêmio das opções
E gerar um relatório de execução
```

### CA07 — Validação de filtros de vencimento
```gherkin
Dado que o usuário consulta vencimentos com filtro tipo "ANUAL"
Quando o sistema processa a consulta
Então deve retornar erro informando que os valores permitidos são apenas MENSAL e SEMANAL
```

### CA08 — Deleção de ação com cascade
```gherkin
Dado que existe uma ação "PETR4" com opções relacionadas
Quando o usuário solicita a deleção da ação
Então a ação deve ser removida
E todas as opções relacionadas devem ser removidas
```

## Fora do Escopo
- Autenticação e autorização de usuários (será tratado em feature futura)
- Interface web/frontend (sistema é API-only)
- Integração com corretoras para execução de ordens reais
- Cálculo de gregas (delta, gamma, theta, vega) das opções
- Notificações em tempo real (WebSocket, push)
- Histórico de cotações (série temporal)
- Suporte a múltiplas moedas (sistema em Reais BRL)

## Tarefas Atômicas

### Fase 1 — Fundação (Entidades e Repositórios)

1. **[TASK-01] Criar entidade e repositório de Ação** — `Acao.kt`, `AcaoRepository.kt`, `AcaoDto.kt` + testes `@DataJpaTest`
   - Critério de done: entidade persiste, DTO valida nome (5 chars) e nome completo (4-50 chars)
   - Dependências: nenhuma

2. **[TASK-02] Criar entidade e repositório de Vencimento** — `Vencimento.kt`, `VencimentoRepository.kt`, `VencimentoDto.kt` + testes `@DataJpaTest`
   - Critério de done: entidade persiste, valida data futura, tipo Semanal/Mensal, status Aberta/Finalizada
   - Dependências: nenhuma

3. **[TASK-03] Criar entidade e repositório de Opção** — `Opcao.kt`, `OpcaoRepository.kt`, `OpcaoDto.kt` + testes `@DataJpaTest`
   - Critério de done: entidade persiste, valida nome (6-8 chars), ação (5-6 chars), tipo CALL/PUT, modalidade Americana/Europeia, strike > 0, status Aberta/Vencida, TTL default +3 meses
   - Dependências: TASK-01 (constraint com ação)

4. **[TASK-04] Criar entidade e repositório de Carteira** — `Carteira.kt`, `CarteiraRepository.kt`, `CarteiraDto.kt` + testes `@DataJpaTest`
   - Critério de done: entidade persiste, valida nome único, status Ativa/Inativa
   - Dependências: nenhuma

5. **[TASK-05] Criar entidade e repositório de CarteiraOpcao** — `CarteiraOpcao.kt`, `CarteiraOpcaoRepository.kt`, `CarteiraOpcaoDto.kt` + testes `@DataJpaTest`
   - Critério de done: entidade persiste, valida quantidade > 0 e múltiplo de 100, prêmio > 0, situação válida
   - Dependências: TASK-03, TASK-04

### Fase 2 — Services e Regras de Negócio

6. **[TASK-06] Implementar service de Ação** — `AcaoService.kt`, `AcaoServiceImpl.kt` + testes unitários
   - Critério de done: CRUD completo, cascade delete, validações de negócio
   - Dependências: TASK-01

7. **[TASK-07] Implementar service de Vencimento** — `VencimentoService.kt`, `VencimentoServiceImpl.kt` + testes unitários
   - Critério de done: CRUD completo, consulta default 10 ativos ordenados, validações de filtros
   - Dependências: TASK-02

8. **[TASK-08] Implementar service de Opção** — `OpcaoService.kt`, `OpcaoServiceImpl.kt` + testes unitários
   - Critério de done: CRUD completo, cadastro em lote com relatório de erros, validações de negócio, consulta por ação e vencimentos
   - Dependências: TASK-03, TASK-06

9. **[TASK-09] Implementar service de Carteira** — `CarteiraService.kt`, `CarteiraServiceImpl.kt` + testes unitários
   - Critério de done: CRUD completo, soft delete, validação de nome único
   - Dependências: TASK-04

10. **[TASK-10] Implementar service de CarteiraOpcao** — `CarteiraOpcaoService.kt`, `CarteiraOpcaoServiceImpl.kt` + testes unitários
    - Critério de done: CRUD completo, validações de carteira ativa, opção existente, ação correspondente, opção vencida com situação correta
    - Dependências: TASK-05, TASK-08, TASK-09

### Fase 3 — Controllers e API REST

11. **[TASK-11] Implementar controller de Ação** — `AcaoController.kt` + testes `@WebMvcTest`
    - Critério de done: endpoints REST funcionando, validação de entrada, status HTTP corretos
    - Dependências: TASK-06

12. **[TASK-12] Implementar controller de Vencimento** — `VencimentoController.kt` + testes `@WebMvcTest`
    - Critério de done: endpoints REST funcionando, validação de filtros, consulta paginada
    - Dependências: TASK-07

13. **[TASK-13] Implementar controller de Opção** — `OpcaoController.kt` + testes `@WebMvcTest`
    - Critério de done: endpoints REST funcionando, path param para consulta específica, query params para filtros
    - Dependências: TASK-08

14. **[TASK-14] Implementar controller de Carteira** — `CarteiraController.kt` + testes `@WebMvcTest`
    - Critério de done: endpoints REST funcionando, CRUD completo
    - Dependências: TASK-09

15. **[TASK-15] Implementar controller de CarteiraOpcao** — `CarteiraOpcaoController.kt` + testes `@WebMvcTest`
    - Critério de done: endpoints REST funcionando, CRUD completo
    - Dependências: TASK-10

### Fase 4 — Integração Externa e Jobs

16. **[TASK-16] Implementar client HTTP para opcoes.net.br** — `OpcoesNetClient.kt` + testes com `MockK` e `WireMock`
    - Critério de done: client chama API corretamente, mapeia resposta JSON, trata erros
    - Dependências: nenhuma

17. **[TASK-17] Implementar service de atualização de opções** — `AtualizacaoOpcaoService.kt` + testes unitários
    - Critério de done: job diário 8h BR, recupera próximos 3 vencimentos, mapeia campos da API (índice 0, 2, 3, 5, 8), cadastra opção se não existir, atualiza se existir, default 0.01 para strike/prêmio zero, relatório de execução
    - Dependências: TASK-16, TASK-08, TASK-07

### Fase 5 — Motor de Rolagem

18. **[TASK-18] Implementar service de busca de rolagem** — `RolagemService.kt`, `RolagemServiceImpl.kt` + testes unitários
    - Critério de done: consulta opção informada, busca opções da mesma ação e mesmo tipo para vencimentos informados (ou próximos 3), calcula delta prêmio e delta strike, classifica tipo de rolagem, ordena decrescente por delta prêmio
    - Dependências: TASK-08, TASK-07

19. **[TASK-19] Implementar controller de rolagem** — `RolagemController.kt` + testes `@WebMvcTest`
    - Critério de done: endpoint REST para busca de rolagem, validação de opção obrigatória
    - Dependências: TASK-18

### Fase 6 — Ajustes e Validações

20. **[TASK-20] Ajustar VencimentosController com validação de filtros** — `VencimentoController.kt`
    - Critério de done: valida tipo = MENSAL/SEMANAL, status = ABERTA/FINALIZADA
    - Dependências: TASK-12

21. **[TASK-21] Ajustar AtualizacaoOpcaoService para cadastro automático** — `AtualizacaoOpcaoService.kt`
    - Critério de done: cadastra opção se não existir, atualiza se existir
    - Dependências: TASK-17

22. **[TASK-22] Ajustar busca de rolagem por tipo de opção** — `RolagemService.kt`
    - Critério de done: filtra rolagem somente entre opções do mesmo tipo (CALL/CALL, PUT/PUT)
    - Dependências: TASK-18

## Riscos e Dependências

- **Risco**: API opcoes.net.br pode mudar formato ou ficar indisponível → Mitigação: logs detalhados, fallback manual, testes de contrato
- **Risco**: Performance na busca de rolagem com muitas opções → Mitigação: índices no banco, paginação, cache de vencimentos
- **Risco**: Complexidade da feature pode estender prazo → Mitigação: entrega incremental por fases, merge após cada fase
- **Dependência**: TASK-03 depende de TASK-01 (constraint ação-opção)
- **Dependência**: TASK-05 depende de TASK-03 e TASK-04
- **Dependência**: TASK-08 depende de TASK-06
- **Dependência**: TASK-10 depende de TASK-08 e TASK-09
- **Dependência**: TASK-17 depende de TASK-16, TASK-08 e TASK-07
- **Dependência**: TASK-18 depende de TASK-08 e TASK-07

## Matriz de Rastreabilidade

| Requisito | Tasks | Arquivos | Testes |
|-----------|-------|----------|--------|
| RF01 | TASK-03, TASK-08, TASK-13 | `Opcao.kt`, `OpcaoRepository.kt`, `OpcaoService.kt`, `OpcaoController.kt` | `OpcaoServiceTest.kt`, `OpcaoControllerTest.kt` |
| RF02 | TASK-04, TASK-09, TASK-14 | `Carteira.kt`, `CarteiraRepository.kt`, `CarteiraService.kt`, `CarteiraController.kt` | `CarteiraServiceTest.kt`, `CarteiraControllerTest.kt` |
| RF03 | TASK-05, TASK-10, TASK-15 | `CarteiraOpcao.kt`, `CarteiraOpcaoRepository.kt`, `CarteiraOpcaoService.kt`, `CarteiraOpcaoController.kt` | `CarteiraOpcaoServiceTest.kt`, `CarteiraOpcaoControllerTest.kt` |
| RF04 | TASK-13 | `OpcaoController.kt` | `OpcaoControllerTest.kt` |
| RF05 | TASK-03, TASK-08 | `Opcao.kt`, `OpcaoService.kt` | `OpcaoServiceTest.kt` |
| RF06 | TASK-01, TASK-06, TASK-11 | `Acao.kt`, `AcaoRepository.kt`, `AcaoService.kt`, `AcaoController.kt` | `AcaoServiceTest.kt`, `AcaoControllerTest.kt` |
| RF07 | TASK-02, TASK-07, TASK-12 | `Vencimento.kt`, `VencimentoRepository.kt`, `VencimentoService.kt`, `VencimentoController.kt` | `VencimentoServiceTest.kt`, `VencimentoControllerTest.kt` |
| RF08 | TASK-16, TASK-17 | `OpcoesNetClient.kt`, `AtualizacaoOpcaoService.kt` | `OpcoesNetClientTest.kt`, `AtualizacaoOpcaoServiceTest.kt` |
| RF09 | TASK-20 | `VencimentoController.kt` | `VencimentoControllerTest.kt` |
| RF10 | TASK-21 | `AtualizacaoOpcaoService.kt` | `AtualizacaoOpcaoServiceTest.kt` |
| RF11 | TASK-18, TASK-19 | `RolagemService.kt`, `RolagemController.kt` | `RolagemServiceTest.kt`, `RolagemControllerTest.kt` |
| RF12 | TASK-21, TASK-22 | `AtualizacaoOpcaoService.kt`, `RolagemService.kt` | `AtualizacaoOpcaoServiceTest.kt`, `RolagemServiceTest.kt` |

## Complexidade: Grande
## Próximo: orquestrador (via skill())
