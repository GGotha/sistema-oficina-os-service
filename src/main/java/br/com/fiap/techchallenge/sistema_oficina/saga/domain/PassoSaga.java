package br.com.fiap.techchallenge.sistema_oficina.saga.domain;

public enum PassoSaga {
    INICIADA,
    ORCAMENTO_SOLICITADO,
    AGUARDANDO_APROVACAO,
    EM_EXECUCAO,
    AGUARDANDO_PAGAMENTO,
    CONCLUIDA,
    PAGAMENTO_PENDENTE,
    CANCELADA
}
