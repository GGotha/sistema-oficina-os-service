package br.com.fiap.techchallenge.sistema_oficina.ordemservico.domain;

import br.com.fiap.techchallenge.sistema_oficina.ordemservico.domain.shared.DomainException;
import br.com.fiap.techchallenge.sistema_oficina.ordemservico.domain.valueobjects.StatusOrdemServico;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class StatusOrdemServicoTest {

    @Test
    void deveCriarStatusValidoNormalizandoTexto() {
        assertThat(StatusOrdemServico.criar("recebida").getValor()).isEqualTo(StatusOrdemServico.RECEBIDA);
        assertThat(StatusOrdemServico.criar(" paga ").getValor()).isEqualTo(StatusOrdemServico.PAGA);
    }

    @Test
    void deveRejeitarStatusInvalido() {
        assertThatThrownBy(() -> StatusOrdemServico.criar("VOANDO")).isInstanceOf(DomainException.class);
        assertThatThrownBy(() -> StatusOrdemServico.criar(" ")).isInstanceOf(DomainException.class);
    }

    @Test
    void factoriesDevemProduzirOsValoresCorretos() {
        assertThat(StatusOrdemServico.recebida().getValor()).isEqualTo(StatusOrdemServico.RECEBIDA);
        assertThat(StatusOrdemServico.aguardandoAprovacao().getValor()).isEqualTo(StatusOrdemServico.AGUARDANDO_APROVACAO);
        assertThat(StatusOrdemServico.emExecucao().getValor()).isEqualTo(StatusOrdemServico.EM_EXECUCAO);
        assertThat(StatusOrdemServico.finalizada().getValor()).isEqualTo(StatusOrdemServico.FINALIZADA);
        assertThat(StatusOrdemServico.aguardandoPagamento().getValor()).isEqualTo(StatusOrdemServico.AGUARDANDO_PAGAMENTO);
        assertThat(StatusOrdemServico.paga().getValor()).isEqualTo(StatusOrdemServico.PAGA);
        assertThat(StatusOrdemServico.entregue().getValor()).isEqualTo(StatusOrdemServico.ENTREGUE);
        assertThat(StatusOrdemServico.cancelada().getValor()).isEqualTo(StatusOrdemServico.CANCELADA);
    }

    @Test
    void deveExporDescricaoLegivel() {
        assertThat(StatusOrdemServico.aguardandoPagamento().getDescricao()).isEqualTo("Aguardando pagamento");
        assertThat(StatusOrdemServico.cancelada().getDescricao()).isEqualTo("Cancelada");
    }

    @Test
    void deveCompararPorValor() {
        assertThat(StatusOrdemServico.paga()).isEqualTo(StatusOrdemServico.criar("PAGA"));
        assertThat(StatusOrdemServico.paga()).hasSameHashCodeAs(StatusOrdemServico.criar("PAGA"));
        assertThat(StatusOrdemServico.paga()).isNotEqualTo(StatusOrdemServico.recebida());
        assertThat(StatusOrdemServico.paga().toString()).isEqualTo("PAGA");
    }
}
