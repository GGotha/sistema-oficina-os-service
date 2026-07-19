package br.com.fiap.techchallenge.sistema_oficina.ordemservico.application.usecases;

import br.com.fiap.techchallenge.sistema_oficina.ordemservico.domain.models.OrdemServico;

import java.util.UUID;

public interface BuscarOrdemServicoPorIdUseCase {
    OrdemServico executar(UUID id);
}
