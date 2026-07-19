package br.com.fiap.techchallenge.sistema_oficina.ordemservico.application.dtos;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

public record CriarOrdemServicoRequestDTO(
        @NotNull UUID clienteId,
        @NotNull UUID veiculoId,
        @NotBlank String descricao,
        @Valid List<ItemOrdemServicoRequestDTO> itens
) {
}
