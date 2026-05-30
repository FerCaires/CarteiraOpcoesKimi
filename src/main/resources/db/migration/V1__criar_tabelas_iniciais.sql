CREATE TABLE acoes (
    nome VARCHAR(5) PRIMARY KEY,
    nome_completo VARCHAR(50) NOT NULL,
    data_criacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    data_atualizacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE vencimentos (
    id SERIAL PRIMARY KEY,
    data_vencimento DATE NOT NULL,
    tipo VARCHAR(10) NOT NULL CHECK (tipo IN ('SEMANAL', 'MENSAL')),
    status VARCHAR(10) NOT NULL CHECK (status IN ('ABERTA', 'FINALIZADA')),
    data_atualizacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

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

CREATE TABLE carteiras (
    id SERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL UNIQUE,
    status VARCHAR(10) NOT NULL CHECK (status IN ('ATIVA', 'INATIVA')),
    data_criacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    data_atualizacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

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
