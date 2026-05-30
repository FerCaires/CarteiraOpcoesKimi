# Codebase — Negócio

## Domínios

### 1. Ação (Ativo Objeto)
Representa uma ação listada na B3. É o ativo objeto das opções.

- **Nome**: Ticker da ação (ex: PETR4, BBAS3) — 5 caracteres
- **Nome Completo**: Descrição completa (ex: Petróleo Brasileiro S.A.)
- **Relacionamento**: Uma ação pode ter N opções

### 2. Opção
Representa um contrato de opção de compra (CALL) ou venda (PUT) sobre uma ação.

- **Nome**: Código da opção (ex: PETRG35, BBASG136) — 6-8 caracteres
- **Ação**: Ticker da ação objeto (FK)
- **Tipo**: CALL (direito de compra) ou PUT (direito de venda)
- **Modalidade**: Americana (exercício antecipado) ou Europeia (exercício no vencimento)
- **Data de Vencimento**: Data de expiração do contrato
- **Strike**: Preço de exercício da opção
- **Valor Prêmio**: Valor de mercado da opção (atualizado via API)
- **Status**: Aberta (ativa) ou Vencida (expirada)
- **Data Expiração (TTL)**: Data de validade do registro no sistema

### 3. Vencimento
Representa uma data de vencimento disponível para opções na B3.

- **Data Vencimento**: Data específica
- **Tipo**: Semanal ou Mensal
- **Status**: Aberta (futura) ou Finalizada (passada)

### 4. Carteira
Representa uma carteira de investimentos do usuário.

- **Id**: Identificador único
- **Nome**: Nome da carteira (único)
- **Status**: Ativa ou Inativa (soft delete)

### 5. CarteiraOpcao
Representa a associação entre uma carteira e uma opção (posição do investidor).

- **Carteira**: FK para Carteira
- **Ação**: Nome da ação (redundância para performance)
- **Opção**: Nome da opção (FK)
- **Quantidade**: Quantidade de contratos (múltiplo de 100)
- **Prêmio Recebido**: Valor do prêmio recebido na venda
- **Situação**: Aberta, Exercida, Rolada, Finalizada

## Fluxos Principais

### Fluxo 1: Cadastro de Opção
```
Usuário → Controller → Service → Repository → Banco
                ↓
         Validações (nome, ação, tipo, modalidade, strike, status, TTL)
```

### Fluxo 2: Atualização Diária (Job)
```
Scheduler (8h BR) → AtualizacaoOpcaoService
    ↓
VencimentoService (próximos 3 vencimentos)
    ↓
AcaoService (ações listadas)
    ↓
Para cada ação:
    OpcoesNetClient (API opcoes.net.br)
    ↓
    Mapeamento dos campos (índices 0, 2, 3, 5, 8)
    ↓
    OpcaoService (cadastra se não existir, atualiza se existir)
    ↓
Relatório de execução
```

### Fluxo 3: Busca de Rolagem
```
Usuário → Controller → RolagemService
    ↓
OpcaoService (consulta opção informada)
    ↓
VencimentoService (próximos 3 vencimentos se não informados)
    ↓
OpcaoService (consulta opções da mesma ação, mesmo tipo, para vencimentos)
    ↓
Para cada opção analisada:
    Delta Prêmio = prêmio analisada - prêmio informada
    Delta Strike = strike analisada - strike informada
    Classificação do tipo de rolagem
    ↓
Ordenação decrescente por delta prêmio
    ↓
Response com lista de rolagens
```

## Regras de Negócio Críticas

1. **Nome da opção**: 6-8 caracteres
2. **Nome da ação**: 5-6 caracteres (na opção), exatamente 5 (no cadastro de ação)
3. **Quantidade**: > 0 e múltiplo de 100
4. **Strike e Prêmio**: > 0
5. **Opção vencida + situação Aberta**: PROIBIDO (deve ser Finalizada, Rolada ou Exercida)
6. **Rolagem**: Somente entre opções do MESMO tipo (CALL/CALL, PUT/PUT)
7. **Atualização automática**: Se opção não existir, cadastrar. Se existir, atualizar. Default 0.01 para valores zero.
8. **Soft delete**: Carteira (status Inativa), Ação (cascade delete nas opções)

## Integração Externa

### opcoes.net.br
- **URL**: `https://opcoes.net.br/listaopcoes/completa`
- **Método**: GET
- **Parâmetros**: `idAcao`, `vencimentos`, `au`, `uinhc`, `idLista`, `listarVencimentos`, `cotacoes`
- **Response**: JSON com `cotacoesOpcoes` (array de arrays)
- **Mapeamento**:
  - `[0]` = Nome Opção (split por `_`, primeira parte)
  - `[2]` = Tipo (CALL/PUT)
  - `[3]` = Modalidade (A=Americana, E=Europeia)
  - `[5]` = Strike
  - `[8]` = Valor Prêmio (Último)

## Glossário

- **CALL**: Direito de comprar uma ação por um preço fixo até uma data
- **PUT**: Direito de vender uma ação por um preço fixo até uma data
- **Strike**: Preço de exercício da opção
- **Prêmio**: Valor pago/recebido pelo direito da opção
- **Vencimento**: Data de expiração do contrato
- **Rolagem**: Técnica de postergar obrigação recomprando opção atual e vendendo para vencimento posterior
- **Rolagem Positiva**: Vender nova opção com prêmio maior que o custo de recompra da atual
- **Rolagem Negativa**: Vender nova opção com prêmio menor que o custo de recompra da atual
- **Delta Prêmio**: Diferença de prêmio entre opção analisada e opção informada
- **Delta Strike**: Diferença de strike entre opção analisada e opção informada
