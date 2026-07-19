package br.com.fiap.techchallenge.sistema_oficina.saga.application.messages;

import java.util.UUID;

public record ExecucaoFalhouEvent(
        UUID sagaId,
        UUID ordemId,
        UUID execucaoId,
        String motivo
) {
}
