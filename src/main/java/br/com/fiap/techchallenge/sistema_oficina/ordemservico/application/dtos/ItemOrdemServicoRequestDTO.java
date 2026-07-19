package br.com.fiap.techchallenge.sistema_oficina.ordemservico.application.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.UUID;

public record ItemOrdemServicoRequestDTO(
        @NotBlank String tipoItem,
        @NotNull UUID itemId,
        @NotBlank String descricao,
        @NotNull @Positive Integer quantidade,
        @NotNull BigDecimal valorUnitario
) {
}
