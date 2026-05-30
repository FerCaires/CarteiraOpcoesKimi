# Memoria de Tasks

| ID | Feature | Titulo | Descricao | Arquivos Afetados | Data | Status |
|----|---------|--------|-----------|-------------------|------|--------|
| TASK-01 | sistema-carteira-opcoes | Criar entidade e repositório de Ação | Entidade Acao, repository, DTO com validações | `Acao.kt`, `AcaoRepository.kt`, `AcaoDto.kt` | 2026-05-30 | CONCLUIDO |
| TASK-02 | sistema-carteira-opcoes | Criar entidade e repositório de Vencimento | Entidade Vencimento, repository, DTO com validações | `Vencimento.kt`, `VencimentoRepository.kt`, `VencimentoDto.kt` | 2026-05-30 | CONCLUIDO |
| TASK-03 | sistema-carteira-opcoes | Criar entidade e repositório de Opção | Entidade Opcao, repository, DTO com validações e constraint com ação | `Opcao.kt`, `OpcaoRepository.kt`, `OpcaoDto.kt` | 2026-05-30 | CONCLUIDO |
| TASK-04 | sistema-carteira-opcoes | Criar entidade e repositório de Carteira | Entidade Carteira, repository, DTO com validações | `Carteira.kt`, `CarteiraRepository.kt`, `CarteiraDto.kt` | 2026-05-30 | CONCLUIDO |
| TASK-05 | sistema-carteira-opcoes | Criar entidade e repositório de CarteiraOpcao | Entidade CarteiraOpcao, repository, DTO com validações | `CarteiraOpcao.kt`, `CarteiraOpcaoRepository.kt`, `CarteiraOpcaoDto.kt` | 2026-05-30 | CONCLUIDO |
| TASK-06 | sistema-carteira-opcoes | Implementar service de Ação | CRUD, cascade delete, validações de negócio | `AcaoService.kt`, `AcaoServiceImpl.kt` | 2026-05-30 | CONCLUIDO |
| TASK-07 | sistema-carteira-opcoes | Implementar service de Vencimento | CRUD, consulta paginada, validações de filtros | `VencimentoService.kt`, `VencimentoServiceImpl.kt` | 2026-05-30 | CONCLUIDO |
| TASK-08 | sistema-carteira-opcoes | Implementar service de Opção | CRUD, cadastro em lote, consultas por ação/vencimento | `OpcaoService.kt`, `OpcaoServiceImpl.kt` | 2026-05-30 | CONCLUIDO |
| TASK-09 | sistema-carteira-opcoes | Implementar service de Carteira | CRUD, soft delete, validação nome único | `CarteiraService.kt`, `CarteiraServiceImpl.kt` | 2026-05-30 | CONCLUIDO |
| TASK-10 | sistema-carteira-opcoes | Implementar service de CarteiraOpcao | CRUD, validações de carteira ativa, opção existente | `CarteiraOpcaoService.kt`, `CarteiraOpcaoServiceImpl.kt` | 2026-05-30 | CONCLUIDO |
| TASK-11 | sistema-carteira-opcoes | Implementar controller de Ação | Endpoints REST, validação de entrada | `AcaoController.kt` | 2026-05-30 | CONCLUIDO |
| TASK-12 | sistema-carteira-opcoes | Implementar controller de Vencimento | Endpoints REST, validação de filtros | `VencimentoController.kt` | 2026-05-30 | CONCLUIDO |
| TASK-13 | sistema-carteira-opcoes | Implementar controller de Opção | Endpoints REST, path param, query params | `OpcaoController.kt` | 2026-05-30 | CONCLUIDO |
| TASK-14 | sistema-carteira-opcoes | Implementar controller de Carteira | Endpoints REST, CRUD completo | `CarteiraController.kt` | 2026-05-30 | CONCLUIDO |
| TASK-15 | sistema-carteira-opcoes | Implementar controller de CarteiraOpcao | Endpoints REST, CRUD completo | `CarteiraOpcaoController.kt` | 2026-05-30 | CONCLUIDO |
| TASK-16 | sistema-carteira-opcoes | Implementar client HTTP para opcoes.net.br | Client HTTP, mapeamento de resposta, tratamento de erros | `OpcoesNetClient.kt` | 2026-05-30 | CONCLUIDO |
| TASK-17 | sistema-carteira-opcoes | Implementar service de atualização de opções | Job diário, integração com API, relatório | `AtualizacaoOpcaoService.kt` | 2026-05-30 | CONCLUIDO |
| TASK-18 | sistema-carteira-opcoes | Implementar service de busca de rolagem | Cálculo de deltas, classificação de rolagem | `RolagemService.kt`, `RolagemServiceImpl.kt` | 2026-05-30 | CONCLUIDO |
| TASK-19 | sistema-carteira-opcoes | Implementar controller de rolagem | Endpoint REST para busca de rolagem | `RolagemController.kt` | 2026-05-30 | CONCLUIDO |
| TASK-20 | sistema-carteira-opcoes | Ajustar VencimentosController com validação de filtros | Validação tipo e status nos filtros | `VencimentoController.kt` | 2026-05-30 | CONCLUIDO |
| TASK-21 | sistema-carteira-opcoes | Ajustar AtualizacaoOpcaoService para cadastro automático | Cadastro automático de opção inexistente | `AtualizacaoOpcaoService.kt` | 2026-05-30 | CONCLUIDO |
| TASK-22 | sistema-carteira-opcoes | Ajustar busca de rolagem por tipo de opção | Filtrar rolagem por mesmo tipo CALL/CALL ou PUT/PUT | `RolagemService.kt` | 2026-05-30 | CONCLUIDO |
