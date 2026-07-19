package br.com.fiap.techchallenge.sistema_oficina.ordemservico.application.dtos;

import jakarta.validation.constraints.NotBlank;

public record AtualizarStatusRequestDTO(
        @NotBlank String status
) {
}
