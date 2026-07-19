package br.com.fiap.techchallenge.sistema_oficina.ordemservico.application.dtos;

import java.math.BigDecimal;
import java.util.UUID;

public record ItemOrdemServicoResponseDTO(
        UUID id,
        String tipoItem,
        UUID itemId,
        String descricao,
        Integer quantidade,
        BigDecimal valorUnitario,
        BigDecimal valorTotal
) {
}
