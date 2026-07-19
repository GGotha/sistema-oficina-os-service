package br.com.fiap.techchallenge.sistema_oficina.ordemservico.application.usecases.impl;

import br.com.fiap.techchallenge.sistema_oficina.ordemservico.application.usecases.BuscarOrdemServicoPorIdUseCase;
import br.com.fiap.techchallenge.sistema_oficina.ordemservico.domain.models.OrdemServico;
import br.com.fiap.techchallenge.sistema_oficina.ordemservico.domain.repository.OrdemServicoRepository;
import br.com.fiap.techchallenge.sistema_oficina.ordemservico.domain.shared.OrdemServicoNotFoundException;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class BuscarOrdemServicoPorIdUseCaseImpl implements BuscarOrdemServicoPorIdUseCase {

    private final OrdemServicoRepository repository;

    public BuscarOrdemServicoPorIdUseCaseImpl(OrdemServicoRepository repository) {
        this.repository = repository;
    }

    @Override
    public OrdemServico executar(UUID id) {
        return repository.buscarPorId(id)
                .orElseThrow(() -> new OrdemServicoNotFoundException("Ordem de serviço não encontrada: " + id));
    }
}
