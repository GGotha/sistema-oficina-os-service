package br.com.fiap.techchallenge.sistema_oficina.saga.domain;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SagaTest {

    @Test
    void deveIniciarEmAndamentoComPassoInicial() {
        Saga saga = Saga.iniciar(UUID.randomUUID());
        assertThat(saga.getStatus()).isEqualTo(StatusSaga.EM_ANDAMENTO);
        assertThat(saga.getPassoAtual()).isEqualTo(PassoSaga.INICIADA);
        assertThat(saga.isEmAndamento()).isTrue();
        assertThat(saga.getHistorico()).hasSize(1);
    }

    @Test
    void deveAvancarRegistrandoHistorico() {
        Saga saga = Saga.iniciar(UUID.randomUUID());
        saga.avancar(PassoSaga.ORCAMENTO_SOLICITADO, "solicitado");
        assertThat(saga.getPassoAtual()).isEqualTo(PassoSaga.ORCAMENTO_SOLICITADO);
        assertThat(saga.getHistorico()).hasSize(2);
    }

    @Test
    void deveConcluir() {
        Saga saga = Saga.iniciar(UUID.randomUUID());
        saga.concluir();
        assertThat(saga.getStatus()).isEqualTo(StatusSaga.CONCLUIDO);
        assertThat(saga.getPassoAtual()).isEqualTo(PassoSaga.CONCLUIDA);
        assertThat(saga.isEmAndamento()).isFalse();
    }

    @Test
    void deveCompensarComMotivo() {
        Saga saga = Saga.iniciar(UUID.randomUUID());
        saga.compensar("falha");
        assertThat(saga.getStatus()).isEqualTo(StatusSaga.COMPENSADO);
        assertThat(saga.getPassoAtual()).isEqualTo(PassoSaga.CANCELADA);
        assertThat(saga.getMotivoFalha()).isEqualTo("falha");
    }

    @Test
    void deveMarcarPagamentoPendenteSemEncerrar() {
        Saga saga = Saga.iniciar(UUID.randomUUID());
        saga.marcarPagamentoPendente("recusado");
        assertThat(saga.getPassoAtual()).isEqualTo(PassoSaga.PAGAMENTO_PENDENTE);
        assertThat(saga.isEmAndamento()).isTrue();
    }

    @Test
    void deveGuardarReferencias() {
        Saga saga = Saga.iniciar(UUID.randomUUID());
        UUID orcamento = UUID.randomUUID();
        UUID execucao = UUID.randomUUID();
        UUID pagamento = UUID.randomUUID();
        saga.definirOrcamento(orcamento);
        saga.definirExecucao(execucao);
        saga.definirPagamento(pagamento);
        assertThat(saga.getOrcamentoId()).isEqualTo(orcamento);
        assertThat(saga.getExecucaoId()).isEqualTo(execucao);
        assertThat(saga.getPagamentoId()).isEqualTo(pagamento);
    }

    @Test
    void naoDeveAvancarAposConcluir() {
        Saga saga = Saga.iniciar(UUID.randomUUID());
        saga.concluir();
        assertThatThrownBy(() -> saga.avancar(PassoSaga.EM_EXECUCAO, "x"))
                .isInstanceOf(IllegalStateException.class);
    }
}
