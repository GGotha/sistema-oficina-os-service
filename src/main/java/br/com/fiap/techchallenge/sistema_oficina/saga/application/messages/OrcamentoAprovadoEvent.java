package br.com.fiap.techchallenge.sistema_oficina.saga.application.messages;

import java.util.UUID;

public record OrcamentoAprovadoEvent(
        UUID sagaId,
        UUID ordemId,
        UUID orcamentoId
) {
}
