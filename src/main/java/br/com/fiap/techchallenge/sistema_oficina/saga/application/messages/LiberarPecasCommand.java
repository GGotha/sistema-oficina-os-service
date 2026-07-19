package br.com.fiap.techchallenge.sistema_oficina.saga.application.messages;

import java.util.UUID;

public record LiberarPecasCommand(
        UUID sagaId,
        UUID ordemId,
        UUID execucaoId
) {
}
