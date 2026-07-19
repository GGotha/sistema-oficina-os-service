package br.com.fiap.techchallenge.sistema_oficina.saga.application.messages;

import java.math.BigDecimal;
import java.util.UUID;

public record ItemComando(
        String tipoItem,
        UUID itemId,
        String descricao,
        Integer quantidade,
        BigDecimal valorUnitario
) {
}
