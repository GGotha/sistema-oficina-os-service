package br.com.fiap.techchallenge.sistema_oficina.integration.billing;

import java.math.BigDecimal;
import java.util.UUID;

public record OrcamentoView(
        UUID id,
        String status,
        BigDecimal valorTotal
) {
}
