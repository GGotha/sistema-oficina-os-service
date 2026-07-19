CREATE TABLE saga_ordem_servico (
    id UUID PRIMARY KEY,
    ordem_id UUID NOT NULL,
    passo_atual VARCHAR(40) NOT NULL,
    status VARCHAR(20) NOT NULL,
    orcamento_id UUID,
    execucao_id UUID,
    pagamento_id UUID,
    motivo_falha VARCHAR(500),
    dt_inicio TIMESTAMP NOT NULL,
    dt_atualizacao TIMESTAMP NOT NULL,
    historico_json TEXT
);

CREATE INDEX idx_saga_ordem ON saga_ordem_servico (ordem_id);
