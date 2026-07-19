package br.com.fiap.techchallenge.sistema_oficina.ordemservico.application.usecases.impl;

import br.com.fiap.techchallenge.sistema_oficina.ordemservico.application.usecases.AtualizarStatusOrdemServicoUseCase;
import br.com.fiap.techchallenge.sistema_oficina.ordemservico.domain.models.OrdemServico;
import br.com.fiap.techchallenge.sistema_oficina.ordemservico.domain.repository.OrdemServicoRepository;
import br.com.fiap.techchallenge.sistema_oficina.ordemservico.domain.shared.DomainException;
import br.com.fiap.techchallenge.sistema_oficina.ordemservico.domain.shared.OrdemServicoNotFoundException;
import br.com.fiap.techchallenge.sistema_oficina.ordemservico.domain.valueobjects.StatusOrdemServico;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class AtualizarStatusOrdemServicoUseCaseImpl implements AtualizarStatusOrdemServicoUseCase {

    private final OrdemServicoRepository repository;

    public AtualizarStatusOrdemServicoUseCaseImpl(OrdemServicoRepository repository) {
        this.repository = repository;
    }

    @Override
    public OrdemServico executar(UUID id, String novoStatus) {
        OrdemServico ordem = repository.buscarPorId(id)
                .orElseThrow(() -> new OrdemServicoNotFoundException("Ordem de serviço não encontrada: " + id));
        aplicarTransicao(ordem, novoStatus.trim().toUpperCase());
        return repository.salvar(ordem);
    }

    private void aplicarTransicao(OrdemServico ordem, String status) {
        switch (status) {
            case StatusOrdemServico.EM_DIAGNOSTICO -> ordem.iniciarDiagnostico();
            case StatusOrdemServico.AGUARDANDO_APROVACAO -> ordem.aguardarAprovacao();
            case StatusOrdemServico.EM_EXECUCAO -> ordem.iniciarExecucao();
            case StatusOrdemServico.FINALIZADA -> ordem.finalizar();
            case StatusOrdemServico.AGUARDANDO_PAGAMENTO -> ordem.gerarCobranca();
            case StatusOrdemServico.PAGA -> ordem.pagar();
            case StatusOrdemServico.ENTREGUE -> ordem.entregar();
            case StatusOrdemServico.CANCELADA -> ordem.cancelar();
            default -> throw new DomainException("Transição de status não suportada: " + status);
        }
    }
}
