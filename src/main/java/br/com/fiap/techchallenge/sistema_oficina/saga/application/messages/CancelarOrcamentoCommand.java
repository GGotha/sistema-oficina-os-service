package br.com.fiap.techchallenge.sistema_oficina.saga.application.messages;

import java.util.UUID;

public record CancelarOrcamentoCommand(
        UUID sagaId,
        UUID ordemId,
        UUID orcamentoId
) {
}
