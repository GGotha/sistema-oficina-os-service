package br.com.fiap.techchallenge.sistema_oficina.saga.application;

import br.com.fiap.techchallenge.sistema_oficina.ordemservico.application.ports.SagaStarterPort;
import br.com.fiap.techchallenge.sistema_oficina.ordemservico.domain.models.OrdemServico;
import br.com.fiap.techchallenge.sistema_oficina.ordemservico.domain.repository.OrdemServicoRepository;
import br.com.fiap.techchallenge.sistema_oficina.ordemservico.domain.shared.OrdemServicoNotFoundException;
import br.com.fiap.techchallenge.sistema_oficina.saga.application.messages.CancelarOrcamentoCommand;
import br.com.fiap.techchallenge.sistema_oficina.saga.application.messages.EnviarExecucaoCommand;
import br.com.fiap.techchallenge.sistema_oficina.saga.application.messages.ExecucaoFalhouEvent;
import br.com.fiap.techchallenge.sistema_oficina.saga.application.messages.ExecucaoFinalizadaEvent;
import br.com.fiap.techchallenge.sistema_oficina.saga.application.messages.GerarCobrancaCommand;
import br.com.fiap.techchallenge.sistema_oficina.saga.application.messages.GerarOrcamentoCommand;
import br.com.fiap.techchallenge.sistema_oficina.saga.application.messages.ItemComando;
import br.com.fiap.techchallenge.sistema_oficina.saga.application.messages.LiberarPecasCommand;
import br.com.fiap.techchallenge.sistema_oficina.saga.application.messages.OrcamentoAprovadoEvent;
import br.com.fiap.techchallenge.sistema_oficina.saga.application.messages.OrcamentoGeradoEvent;
import br.com.fiap.techchallenge.sistema_oficina.saga.application.messages.OrcamentoRejeitadoEvent;
import br.com.fiap.techchallenge.sistema_oficina.saga.application.messages.PagamentoConfirmadoEvent;
import br.com.fiap.techchallenge.sistema_oficina.saga.application.messages.PagamentoRecusadoEvent;
import br.com.fiap.techchallenge.sistema_oficina.saga.domain.PassoSaga;
import br.com.fiap.techchallenge.sistema_oficina.saga.domain.Saga;
import br.com.fiap.techchallenge.sistema_oficina.saga.domain.SagaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class SagaOrchestrator implements SagaStarterPort {

    private static final Logger log = LoggerFactory.getLogger(SagaOrchestrator.class);

    private final SagaRepository sagaRepository;
    private final CommandPublisher commandPublisher;
    private final OrdemServicoRepository ordemRepository;

    public SagaOrchestrator(SagaRepository sagaRepository,
                            CommandPublisher commandPublisher,
                            OrdemServicoRepository ordemRepository) {
        this.sagaRepository = sagaRepository;
        this.commandPublisher = commandPublisher;
        this.ordemRepository = ordemRepository;
    }

    @Override
    public void iniciar(OrdemServico ordem) {
        Saga saga = Saga.iniciar(ordem.getId());
        saga.avancar(PassoSaga.ORCAMENTO_SOLICITADO, "Solicitando orçamento ao billing");
        sagaRepository.salvar(saga);
        commandPublisher.gerarOrcamento(
                new GerarOrcamentoCommand(saga.getId(), ordem.getId(), ordem.getClienteId(), mapearItens(ordem)));
        log.info("Saga {} iniciada para ordem {}", saga.getId(), ordem.getId());
    }

    public void aoOrcamentoGerado(OrcamentoGeradoEvent evento) {
        Saga saga = carregarSaga(evento.ordemId());
        if (!saga.isEmAndamento()) {
            return;
        }
        saga.definirOrcamento(evento.orcamentoId());
        OrdemServico ordem = carregarOrdem(evento.ordemId());
        ordem.aguardarAprovacao();
        ordemRepository.salvar(ordem);
        saga.avancar(PassoSaga.AGUARDANDO_APROVACAO, "Orçamento gerado, aguardando aprovação do cliente");
        sagaRepository.salvar(saga);
    }

    public void aoOrcamentoAprovado(OrcamentoAprovadoEvent evento) {
        Saga saga = carregarSaga(evento.ordemId());
        if (!saga.isEmAndamento()) {
            return;
        }
        OrdemServico ordem = carregarOrdem(evento.ordemId());
        ordem.iniciarExecucao();
        ordemRepository.salvar(ordem);
        saga.avancar(PassoSaga.EM_EXECUCAO, "Orçamento aprovado, enviado para execução");
        sagaRepository.salvar(saga);
        commandPublisher.enviarParaExecucao(
                new EnviarExecucaoCommand(saga.getId(), ordem.getId(), saga.getOrcamentoId(), mapearItens(ordem)));
    }

    public void aoOrcamentoRejeitado(OrcamentoRejeitadoEvent evento) {
        Saga saga = carregarSaga(evento.ordemId());
        if (!saga.isEmAndamento()) {
            return;
        }
        OrdemServico ordem = carregarOrdem(evento.ordemId());
        ordem.cancelar();
        ordemRepository.salvar(ordem);
        saga.compensar("Orçamento rejeitado pelo cliente");
        sagaRepository.salvar(saga);
    }

    public void aoExecucaoFinalizada(ExecucaoFinalizadaEvent evento) {
        Saga saga = carregarSaga(evento.ordemId());
        if (!saga.isEmAndamento()) {
            return;
        }
        saga.definirExecucao(evento.execucaoId());
        OrdemServico ordem = carregarOrdem(evento.ordemId());
        ordem.finalizar();
        ordem.gerarCobranca();
        ordemRepository.salvar(ordem);
        saga.avancar(PassoSaga.AGUARDANDO_PAGAMENTO, "Execução finalizada, gerando cobrança");
        sagaRepository.salvar(saga);
        commandPublisher.gerarCobranca(
                new GerarCobrancaCommand(saga.getId(), ordem.getId(), saga.getOrcamentoId(), ordem.getValorTotal()));
    }

    public void aoExecucaoFalhou(ExecucaoFalhouEvent evento) {
        Saga saga = carregarSaga(evento.ordemId());
        if (!saga.isEmAndamento()) {
            return;
        }
        saga.definirExecucao(evento.execucaoId());
        OrdemServico ordem = carregarOrdem(evento.ordemId());
        ordem.cancelar();
        ordemRepository.salvar(ordem);
        commandPublisher.liberarPecas(
                new LiberarPecasCommand(saga.getId(), ordem.getId(), evento.execucaoId()));
        commandPublisher.cancelarOrcamento(
                new CancelarOrcamentoCommand(saga.getId(), ordem.getId(), saga.getOrcamentoId()));
        saga.compensar("Falha na execução: " + evento.motivo());
        sagaRepository.salvar(saga);
        log.warn("Saga {} compensada por falha na execução da ordem {}", saga.getId(), ordem.getId());
    }

    public void aoPagamentoConfirmado(PagamentoConfirmadoEvent evento) {
        Saga saga = carregarSaga(evento.ordemId());
        if (!saga.isEmAndamento()) {
            return;
        }
        saga.definirPagamento(evento.pagamentoId());
        OrdemServico ordem = carregarOrdem(evento.ordemId());
        ordem.pagar();
        ordemRepository.salvar(ordem);
        saga.concluir();
        sagaRepository.salvar(saga);
        log.info("Saga {} concluída para ordem {}", saga.getId(), ordem.getId());
    }

    public void aoPagamentoRecusado(PagamentoRecusadoEvent evento) {
        Saga saga = carregarSaga(evento.ordemId());
        if (!saga.isEmAndamento()) {
            return;
        }
        saga.definirPagamento(evento.pagamentoId());
        saga.marcarPagamentoPendente("Pagamento recusado: " + evento.motivo());
        sagaRepository.salvar(saga);
    }

    private List<ItemComando> mapearItens(OrdemServico ordem) {
        return ordem.getItens().stream()
                .map(item -> new ItemComando(
                        item.getTipoItem().name(),
                        item.getItemId(),
                        item.getDescricao(),
                        item.getQuantidade(),
                        item.getValorUnitario()))
                .toList();
    }

    private Saga carregarSaga(UUID ordemId) {
        return sagaRepository.buscarPorOrdemId(ordemId)
                .orElseThrow(() -> new IllegalStateException("Saga não encontrada para ordem " + ordemId));
    }

    private OrdemServico carregarOrdem(UUID ordemId) {
        return ordemRepository.buscarPorId(ordemId)
                .orElseThrow(() -> new OrdemServicoNotFoundException("Ordem de serviço não encontrada: " + ordemId));
    }
}
