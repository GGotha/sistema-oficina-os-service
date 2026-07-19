CREATE TABLE ordens_servico (
    id UUID PRIMARY KEY,
    cliente_id UUID NOT NULL,
    veiculo_id UUID NOT NULL,
    descricao VARCHAR(1000) NOT NULL,
    valor_total NUMERIC(15, 2) NOT NULL,
    status VARCHAR(40) NOT NULL,
    dt_criacao TIMESTAMP NOT NULL,
    dt_atualizacao TIMESTAMP,
    dt_exclusao TIMESTAMP,
    dt_inicio_execucao TIMESTAMP,
    dt_fim_execucao TIMESTAMP
);

CREATE TABLE itens_ordem_servico (
    id UUID PRIMARY KEY,
    ordem_servico_id UUID NOT NULL REFERENCES ordens_servico(id),
    tipo_item VARCHAR(20) NOT NULL,
    item_id UUID NOT NULL,
    descricao VARCHAR(500) NOT NULL,
    quantidade INTEGER NOT NULL,
    valor_unitario NUMERIC(15, 2) NOT NULL,
    valor_total NUMERIC(15, 2) NOT NULL
);

CREATE INDEX idx_ordens_servico_cliente ON ordens_servico (cliente_id);
CREATE INDEX idx_ordens_servico_status ON ordens_servico (status);
CREATE INDEX idx_itens_os_ordem ON itens_ordem_servico (ordem_servico_id);
