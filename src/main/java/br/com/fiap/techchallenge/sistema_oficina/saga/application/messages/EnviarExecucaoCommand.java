package br.com.fiap.techchallenge.sistema_oficina.saga.application.messages;

import java.util.List;
import java.util.UUID;

public record EnviarExecucaoCommand(
        UUID sagaId,
        UUID ordemId,
        UUID orcamentoId,
        List<ItemComando> itens
) {
}
