package br.com.fiap.techchallenge.sistema_oficina.saga.application.messages;

import java.util.UUID;

public record PagamentoConfirmadoEvent(
        UUID sagaId,
        UUID ordemId,
        UUID pagamentoId
) {
}
