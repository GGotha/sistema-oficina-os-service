package br.com.fiap.techchallenge.sistema_oficina.saga.application;

import br.com.fiap.techchallenge.sistema_oficina.ordemservico.domain.models.OrdemServico;
import br.com.fiap.techchallenge.sistema_oficina.ordemservico.domain.repository.OrdemServicoRepository;
import br.com.fiap.techchallenge.sistema_oficina.ordemservico.domain.valueobjects.StatusOrdemServico;
import br.com.fiap.techchallenge.sistema_oficina.saga.application.messages.EnviarExecucaoCommand;
import br.com.fiap.techchallenge.sistema_oficina.saga.application.messages.ExecucaoFalhouEvent;
import br.com.fiap.techchallenge.sistema_oficina.saga.application.messages.ExecucaoFinalizadaEvent;
import br.com.fiap.techchallenge.sistema_oficina.saga.application.messages.GerarCobrancaCommand;
import br.com.fiap.techchallenge.sistema_oficina.saga.application.messages.GerarOrcamentoCommand;
import br.com.fiap.techchallenge.sistema_oficina.saga.application.messages.OrcamentoAprovadoEvent;
import br.com.fiap.techchallenge.sistema_oficina.saga.application.messages.OrcamentoGeradoEvent;
import br.com.fiap.techchallenge.sistema_oficina.saga.application.messages.OrcamentoRejeitadoEvent;
import br.com.fiap.techchallenge.sistema_oficina.saga.application.messages.PagamentoConfirmadoEvent;
import br.com.fiap.techchallenge.sistema_oficina.saga.application.messages.PagamentoRecusadoEvent;
import br.com.fiap.techchallenge.sistema_oficina.saga.domain.PassoSaga;
import br.com.fiap.techchallenge.sistema_oficina.saga.domain.Saga;
import br.com.fiap.techchallenge.sistema_oficina.saga.domain.SagaRepository;
import br.com.fiap.techchallenge.sistema_oficina.saga.domain.StatusSaga;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SagaOrchestratorTest {

    private SagaRepository sagaRepository;
    private CommandPublisher commandPublisher;
    private OrdemServicoRepository ordemRepository;
    private SagaOrchestrator orchestrator;

    private final UUID clienteId = UUID.randomUUID();
    private final UUID veiculoId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        sagaRepository = mock(SagaRepository.class);
        commandPublisher = mock(CommandPublisher.class);
        ordemRepository = mock(OrdemServicoRepository.class);
        orchestrator = new SagaOrchestrator(sagaRepository, commandPublisher, ordemRepository);
    }

    @Test
    void iniciarDeveSolicitarOrcamentoEPersistirSaga() {
        OrdemServico ordem = OrdemServico.criarNova(clienteId, veiculoId, "Troca de óleo");

        orchestrator.iniciar(ordem);

        ArgumentCaptor<Saga> sagaCaptor = ArgumentCaptor.forClass(Saga.class);
        verify(sagaRepository).salvar(sagaCaptor.capture());
        assertThat(sagaCaptor.getValue().getPassoAtual()).isEqualTo(PassoSaga.ORCAMENTO_SOLICITADO);

        ArgumentCaptor<GerarOrcamentoCommand> cmdCaptor = ArgumentCaptor.forClass(GerarOrcamentoCommand.class);
        verify(commandPublisher).gerarOrcamento(cmdCaptor.capture());
        assertThat(cmdCaptor.getValue().ordemId()).isEqualTo(ordem.getId());
        assertThat(cmdCaptor.getValue().clienteId()).isEqualTo(clienteId);
    }

    @Test
    void aoOrcamentoGeradoDeveMoverOrdemParaAguardandoAprovacao() {
        UUID ordemId = UUID.randomUUID();
        UUID orcamentoId = UUID.randomUUID();
        prepararSaga(ordemId);
        OrdemServico ordem = ordemComStatus(ordemId, StatusOrdemServico.RECEBIDA);
        when(ordemRepository.buscarPorId(ordemId)).thenReturn(Optional.of(ordem));

        orchestrator.aoOrcamentoGerado(new OrcamentoGeradoEvent(UUID.randomUUID(), ordemId, orcamentoId, BigDecimal.TEN));

        OrdemServico salva = capturarOrdemSalva();
        assertThat(salva.getStatus().getValor()).isEqualTo(StatusOrdemServico.AGUARDANDO_APROVACAO);
    }

    @Test
    void aoOrcamentoAprovadoDeveEnviarParaExecucao() {
        UUID ordemId = UUID.randomUUID();
        UUID orcamentoId = UUID.randomUUID();
        Saga saga = prepararSaga(ordemId);
        saga.definirOrcamento(orcamentoId);
        OrdemServico ordem = ordemComStatus(ordemId, StatusOrdemServico.AGUARDANDO_APROVACAO);
        when(ordemRepository.buscarPorId(ordemId)).thenReturn(Optional.of(ordem));

        orchestrator.aoOrcamentoAprovado(new OrcamentoAprovadoEvent(UUID.randomUUID(), ordemId, orcamentoId));

        OrdemServico salva = capturarOrdemSalva();
        assertThat(salva.getStatus().getValor()).isEqualTo(StatusOrdemServico.EM_EXECUCAO);
        ArgumentCaptor<EnviarExecucaoCommand> captor = ArgumentCaptor.forClass(EnviarExecucaoCommand.class);
        verify(commandPublisher).enviarParaExecucao(captor.capture());
        assertThat(captor.getValue().orcamentoId()).isEqualTo(orcamentoId);
    }

    @Test
    void aoOrcamentoRejeitadoDeveCancelarOrdemECompensarSaga() {
        UUID ordemId = UUID.randomUUID();
        Saga saga = prepararSaga(ordemId);
        OrdemServico ordem = ordemComStatus(ordemId, StatusOrdemServico.RECEBIDA);
        when(ordemRepository.buscarPorId(ordemId)).thenReturn(Optional.of(ordem));

        orchestrator.aoOrcamentoRejeitado(new OrcamentoRejeitadoEvent(UUID.randomUUID(), ordemId, UUID.randomUUID()));

        assertThat(capturarOrdemSalva().getStatus().getValor()).isEqualTo(StatusOrdemServico.CANCELADA);
        assertThat(saga.getStatus()).isEqualTo(StatusSaga.COMPENSADO);
    }

    @Test
    void aoExecucaoFinalizadaDeveGerarCobranca() {
        UUID ordemId = UUID.randomUUID();
        UUID orcamentoId = UUID.randomUUID();
        Saga saga = prepararSaga(ordemId);
        saga.definirOrcamento(orcamentoId);
        OrdemServico ordem = ordemComStatus(ordemId, StatusOrdemServico.EM_EXECUCAO);
        when(ordemRepository.buscarPorId(ordemId)).thenReturn(Optional.of(ordem));

        orchestrator.aoExecucaoFinalizada(new ExecucaoFinalizadaEvent(UUID.randomUUID(), ordemId, UUID.randomUUID()));

        assertThat(capturarOrdemSalva().getStatus().getValor()).isEqualTo(StatusOrdemServico.AGUARDANDO_PAGAMENTO);
        ArgumentCaptor<GerarCobrancaCommand> captor = ArgumentCaptor.forClass(GerarCobrancaCommand.class);
        verify(commandPublisher).gerarCobranca(captor.capture());
        assertThat(captor.getValue().orcamentoId()).isEqualTo(orcamentoId);
    }

    @Test
    void aoExecucaoFalhouDeveCompensarLiberandoPecasECancelandoOrcamento() {
        UUID ordemId = UUID.randomUUID();
        UUID orcamentoId = UUID.randomUUID();
        UUID execucaoId = UUID.randomUUID();
        Saga saga = prepararSaga(ordemId);
        saga.definirOrcamento(orcamentoId);
        OrdemServico ordem = ordemComStatus(ordemId, StatusOrdemServico.EM_EXECUCAO);
        when(ordemRepository.buscarPorId(ordemId)).thenReturn(Optional.of(ordem));

        orchestrator.aoExecucaoFalhou(new ExecucaoFalhouEvent(UUID.randomUUID(), ordemId, execucaoId, "peça indisponível"));

        assertThat(capturarOrdemSalva().getStatus().getValor()).isEqualTo(StatusOrdemServico.CANCELADA);
        verify(commandPublisher).liberarPecas(any());
        verify(commandPublisher).cancelarOrcamento(any());
        assertThat(saga.getStatus()).isEqualTo(StatusSaga.COMPENSADO);
    }

    @Test
    void aoPagamentoConfirmadoDeveConcluirSaga() {
        UUID ordemId = UUID.randomUUID();
        Saga saga = prepararSaga(ordemId);
        OrdemServico ordem = ordemComStatus(ordemId, StatusOrdemServico.AGUARDANDO_PAGAMENTO);
        when(ordemRepository.buscarPorId(ordemId)).thenReturn(Optional.of(ordem));

        orchestrator.aoPagamentoConfirmado(new PagamentoConfirmadoEvent(UUID.randomUUID(), ordemId, UUID.randomUUID()));

        assertThat(capturarOrdemSalva().getStatus().getValor()).isEqualTo(StatusOrdemServico.PAGA);
        assertThat(saga.getStatus()).isEqualTo(StatusSaga.CONCLUIDO);
    }

    @Test
    void aoPagamentoRecusadoDeveMarcarPagamentoPendenteSemCompensar() {
        UUID ordemId = UUID.randomUUID();
        Saga saga = prepararSaga(ordemId);

        orchestrator.aoPagamentoRecusado(new PagamentoRecusadoEvent(UUID.randomUUID(), ordemId, UUID.randomUUID(), "saldo insuficiente"));

        assertThat(saga.getPassoAtual()).isEqualTo(PassoSaga.PAGAMENTO_PENDENTE);
        assertThat(saga.getStatus()).isEqualTo(StatusSaga.EM_ANDAMENTO);
        verify(ordemRepository, never()).salvar(any());
    }

    private Saga prepararSaga(UUID ordemId) {
        Saga saga = Saga.iniciar(ordemId);
        when(sagaRepository.buscarPorOrdemId(ordemId)).thenReturn(Optional.of(saga));
        return saga;
    }

    private OrdemServico ordemComStatus(UUID ordemId, String status) {
        return OrdemServico.reconstituir(ordemId, clienteId, veiculoId, "Serviço", BigDecimal.TEN, status,
                LocalDateTime.now(), null, null);
    }

    private OrdemServico capturarOrdemSalva() {
        ArgumentCaptor<OrdemServico> captor = ArgumentCaptor.forClass(OrdemServico.class);
        verify(ordemRepository).salvar(captor.capture());
        return captor.getValue();
    }
}
