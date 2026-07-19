package br.com.fiap.techchallenge.sistema_oficina.saga.application.messages;

import java.util.UUID;

public record OrcamentoRejeitadoEvent(
        UUID sagaId,
        UUID ordemId,
        UUID orcamentoId
) {
}
