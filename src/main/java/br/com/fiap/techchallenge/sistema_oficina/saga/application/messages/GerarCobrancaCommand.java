package br.com.fiap.techchallenge.sistema_oficina.saga.application.messages;

import java.math.BigDecimal;
import java.util.UUID;

public record GerarCobrancaCommand(
        UUID sagaId,
        UUID ordemId,
        UUID orcamentoId,
        BigDecimal valor
) {
}
