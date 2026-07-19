package br.com.fiap.techchallenge.sistema_oficina.ordemservico.domain;

import br.com.fiap.techchallenge.sistema_oficina.ordemservico.domain.models.OrdemServico;
import br.com.fiap.techchallenge.sistema_oficina.ordemservico.domain.shared.DomainException;
import br.com.fiap.techchallenge.sistema_oficina.ordemservico.domain.valueobjects.StatusOrdemServico;
import br.com.fiap.techchallenge.sistema_oficina.ordemservico.domain.valueobjects.TipoItemOS;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrdemServicoTest {

    private final UUID clienteId = UUID.randomUUID();
    private final UUID veiculoId = UUID.randomUUID();

    private OrdemServico nova() {
        return OrdemServico.criarNova(clienteId, veiculoId, "Revisão completa");
    }

    @Test
    void deveNascerComStatusRecebida() {
        assertThat(nova().getStatus().getValor()).isEqualTo(StatusOrdemServico.RECEBIDA);
    }

    @Test
    void devePercorrerFluxoFelizAteEntregue() {
        OrdemServico os = nova();
        os.aguardarAprovacao();
        assertThat(os.getStatus().getValor()).isEqualTo(StatusOrdemServico.AGUARDANDO_APROVACAO);
        os.iniciarExecucao();
        assertThat(os.getStatus().getValor()).isEqualTo(StatusOrdemServico.EM_EXECUCAO);
        os.finalizar();
        assertThat(os.getStatus().getValor()).isEqualTo(StatusOrdemServico.FINALIZADA);
        os.gerarCobranca();
        assertThat(os.getStatus().getValor()).isEqualTo(StatusOrdemServico.AGUARDANDO_PAGAMENTO);
        os.pagar();
        assertThat(os.getStatus().getValor()).isEqualTo(StatusOrdemServico.PAGA);
        os.entregar();
        assertThat(os.getStatus().getValor()).isEqualTo(StatusOrdemServico.ENTREGUE);
    }

    @Test
    void deveIniciarDiagnosticoEDepoisAguardarAprovacao() {
        OrdemServico os = nova();
        os.iniciarDiagnostico();
        assertThat(os.getStatus().getValor()).isEqualTo(StatusOrdemServico.EM_DIAGNOSTICO);
        os.aguardarAprovacao();
        assertThat(os.getStatus().getValor()).isEqualTo(StatusOrdemServico.AGUARDANDO_APROVACAO);
    }

    @Test
    void devePermitirCancelarEnquantoNaoTerminal() {
        OrdemServico os = nova();
        os.cancelar();
        assertThat(os.getStatus().getValor()).isEqualTo(StatusOrdemServico.CANCELADA);
    }

    @Test
    void naoDeveCancelarOrdemJaEntregue() {
        OrdemServico os = nova();
        os.aguardarAprovacao();
        os.iniciarExecucao();
        os.finalizar();
        os.gerarCobranca();
        os.pagar();
        os.entregar();
        assertThatThrownBy(os::cancelar).isInstanceOf(DomainException.class);
    }

    @Test
    void deveRejeitarTransicoesInvalidas() {
        OrdemServico os = nova();
        assertThatThrownBy(os::iniciarExecucao).isInstanceOf(DomainException.class);
        assertThatThrownBy(os::finalizar).isInstanceOf(DomainException.class);
        assertThatThrownBy(os::pagar).isInstanceOf(DomainException.class);
        assertThatThrownBy(os::entregar).isInstanceOf(DomainException.class);
    }

    @Test
    void deveCalcularValorTotalAoAdicionarItens() {
        OrdemServico os = nova();
        os.adicionarItem(TipoItemOS.PECA, UUID.randomUUID(), "Filtro de óleo", 2, new BigDecimal("30.00"));
        os.adicionarItem(TipoItemOS.SERVICO, UUID.randomUUID(), "Mão de obra", 1, new BigDecimal("100.00"));
        assertThat(os.getValorTotal()).isEqualByComparingTo(new BigDecimal("160.00"));
        assertThat(os.possuiItens()).isTrue();
        assertThat(os.getItens()).hasSize(2);
    }

    @Test
    void deveRemoverItemERecalcular() {
        OrdemServico os = nova();
        os.adicionarItem(TipoItemOS.PECA, UUID.randomUUID(), "Correia", 1, new BigDecimal("50.00"));
        var item = os.getItens().get(0);
        os.removerItem(item.getId());
        assertThat(os.getItens()).isEmpty();
        assertThat(os.getValorTotal()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void naoDeveAdicionarItemAposAprovacao() {
        OrdemServico os = nova();
        os.aguardarAprovacao();
        assertThatThrownBy(() -> os.adicionarItem(TipoItemOS.PECA, UUID.randomUUID(), "Peça", 1, BigDecimal.ONE))
                .isInstanceOf(DomainException.class);
    }
}
