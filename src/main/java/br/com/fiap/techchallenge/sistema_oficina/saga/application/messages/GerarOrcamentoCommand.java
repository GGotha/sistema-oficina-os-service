package br.com.fiap.techchallenge.sistema_oficina.saga.application.messages;

import java.util.List;
import java.util.UUID;

public record GerarOrcamentoCommand(
        UUID sagaId,
        UUID ordemId,
        UUID clienteId,
        List<ItemComando> itens
) {
}
