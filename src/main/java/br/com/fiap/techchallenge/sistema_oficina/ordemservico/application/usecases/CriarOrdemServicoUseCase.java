package br.com.fiap.techchallenge.sistema_oficina.ordemservico.application.usecases;

import br.com.fiap.techchallenge.sistema_oficina.ordemservico.application.dtos.CriarOrdemServicoRequestDTO;
import br.com.fiap.techchallenge.sistema_oficina.ordemservico.domain.models.OrdemServico;

public interface CriarOrdemServicoUseCase {
    OrdemServico executar(CriarOrdemServicoRequestDTO request);
}
