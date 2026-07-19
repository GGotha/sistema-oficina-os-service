package br.com.fiap.techchallenge.sistema_oficina.ordemservico.application.usecases;

import br.com.fiap.techchallenge.sistema_oficina.ordemservico.domain.models.OrdemServico;

import java.util.List;

public interface ListarOrdensServicoUseCase {
    List<OrdemServico> executar();
    List<OrdemServico> executarPorStatus(String status);
}
