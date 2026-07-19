package br.com.fiap.techchallenge.sistema_oficina.ordemservico.application.usecases.impl;

import br.com.fiap.techchallenge.sistema_oficina.ordemservico.application.dtos.CriarOrdemServicoRequestDTO;
import br.com.fiap.techchallenge.sistema_oficina.ordemservico.application.dtos.ItemOrdemServicoRequestDTO;
import br.com.fiap.techchallenge.sistema_oficina.ordemservico.application.ports.SagaStarterPort;
import br.com.fiap.techchallenge.sistema_oficina.ordemservico.application.usecases.CriarOrdemServicoUseCase;
import br.com.fiap.techchallenge.sistema_oficina.ordemservico.domain.models.OrdemServico;
import br.com.fiap.techchallenge.sistema_oficina.ordemservico.domain.repository.OrdemServicoRepository;
import br.com.fiap.techchallenge.sistema_oficina.ordemservico.domain.valueobjects.TipoItemOS;
import org.springframework.stereotype.Service;

@Service
public class CriarOrdemServicoUseCaseImpl implements CriarOrdemServicoUseCase {

    private final OrdemServicoRepository repository;
    private final SagaStarterPort sagaStarter;

    public CriarOrdemServicoUseCaseImpl(OrdemServicoRepository repository, SagaStarterPort sagaStarter) {
        this.repository = repository;
        this.sagaStarter = sagaStarter;
    }

    @Override
    public OrdemServico executar(CriarOrdemServicoRequestDTO request) {
        OrdemServico ordem = OrdemServico.criarNova(request.clienteId(), request.veiculoId(), request.descricao());
        if (request.itens() != null) {
            for (ItemOrdemServicoRequestDTO item : request.itens()) {
                ordem.adicionarItem(
                        TipoItemOS.valueOf(item.tipoItem().toUpperCase()),
                        item.itemId(),
                        item.descricao(),
                        item.quantidade(),
                        item.valorUnitario()
                );
            }
        }
        OrdemServico salva = repository.salvar(ordem);
        sagaStarter.iniciar(salva);
        return salva;
    }
}
