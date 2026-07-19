package br.com.fiap.techchallenge.sistema_oficina.bdd;

import br.com.fiap.techchallenge.sistema_oficina.ordemservico.domain.models.ItemOrdemServico;
import br.com.fiap.techchallenge.sistema_oficina.ordemservico.domain.models.OrdemServico;
import br.com.fiap.techchallenge.sistema_oficina.ordemservico.domain.repository.OrdemServicoRepository;
import br.com.fiap.techchallenge.sistema_oficina.ordemservico.domain.valueobjects.TipoItemOS;
import br.com.fiap.techchallenge.sistema_oficina.saga.application.CommandPublisher;
import br.com.fiap.techchallenge.sistema_oficina.saga.application.SagaOrchestrator;
import br.com.fiap.techchallenge.sistema_oficina.saga.application.messages.CancelarOrcamentoCommand;
import br.com.fiap.techchallenge.sistema_oficina.saga.application.messages.EnviarExecucaoCommand;
import br.com.fiap.techchallenge.sistema_oficina.saga.application.messages.ExecucaoFalhouEvent;
import br.com.fiap.techchallenge.sistema_oficina.saga.application.messages.ExecucaoFinalizadaEvent;
import br.com.fiap.techchallenge.sistema_oficina.saga.application.messages.GerarCobrancaCommand;
import br.com.fiap.techchallenge.sistema_oficina.saga.application.messages.GerarOrcamentoCommand;
import br.com.fiap.techchallenge.sistema_oficina.saga.application.messages.LiberarPecasCommand;
import br.com.fiap.techchallenge.sistema_oficina.saga.application.messages.OrcamentoAprovadoEvent;
import br.com.fiap.techchallenge.sistema_oficina.saga.application.messages.OrcamentoGeradoEvent;
import br.com.fiap.techchallenge.sistema_oficina.saga.domain.Saga;
import br.com.fiap.techchallenge.sistema_oficina.saga.domain.SagaRepository;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

public class SagaSteps {

    private final InMemoryOrdemRepository ordemRepository = new InMemoryOrdemRepository();
    private final InMemorySagaRepository sagaRepository = new InMemorySagaRepository();
    private final RecordingCommandPublisher commandPublisher = new RecordingCommandPublisher();
    private final SagaOrchestrator orchestrator =
            new SagaOrchestrator(sagaRepository, commandPublisher, ordemRepository);

    private OrdemServico ordem;
    private UUID orcamentoId;

    @Given("uma nova ordem de serviço com dois itens")
    public void umaNovaOrdemComDoisItens() {
        ordem = OrdemServico.criarNova(UUID.randomUUID(), UUID.randomUUID(), "Revisão geral");
        ordem.adicionarItem(TipoItemOS.PECA, UUID.randomUUID(), "Filtro", 1, new BigDecimal("50.00"));
        ordem.adicionarItem(TipoItemOS.SERVICO, UUID.randomUUID(), "Mão de obra", 1, new BigDecimal("120.00"));
        ordemRepository.salvar(ordem);
    }

    @When("a saga é iniciada")
    public void aSagaEIniciada() {
        orchestrator.iniciar(ordem);
    }

    @When("o billing informa que o orçamento foi gerado")
    public void orcamentoGerado() {
        orcamentoId = UUID.randomUUID();
        orchestrator.aoOrcamentoGerado(new OrcamentoGeradoEvent(sagaId(), ordem.getId(), orcamentoId, ordem.getValorTotal()));
    }

    @When("o cliente aprova o orçamento")
    public void clienteAprova() {
        orchestrator.aoOrcamentoAprovado(new OrcamentoAprovadoEvent(sagaId(), ordem.getId(), orcamentoId));
    }

    @When("a execução é finalizada")
    public void execucaoFinalizada() {
        orchestrator.aoExecucaoFinalizada(new ExecucaoFinalizadaEvent(sagaId(), ordem.getId(), UUID.randomUUID()));
    }

    @When("o pagamento é confirmado")
    public void pagamentoConfirmado() {
        orchestrator.aoPagamentoConfirmado(
                new br.com.fiap.techchallenge.sistema_oficina.saga.application.messages.PagamentoConfirmadoEvent(
                        sagaId(), ordem.getId(), UUID.randomUUID()));
    }

    @When("a execução falha por {string}")
    public void execucaoFalha(String motivo) {
        orchestrator.aoExecucaoFalhou(new ExecucaoFalhouEvent(sagaId(), ordem.getId(), UUID.randomUUID(), motivo));
    }

    @Then("a saga deve estar com status {string}")
    public void aSagaDeveEstarComStatus(String status) {
        assertThat(sagaRepository.buscarPorOrdemId(ordem.getId()).orElseThrow().getStatus().name()).isEqualTo(status);
    }

    @Then("a ordem de serviço deve estar com status {string}")
    public void aOrdemDeveEstarComStatus(String status) {
        assertThat(ordemRepository.buscarPorId(ordem.getId()).orElseThrow().getStatus().getValor()).isEqualTo(status);
    }

    @Then("o comando de liberar peças deve ter sido enviado")
    public void liberarPecasEnviado() {
        assertThat(commandPublisher.comandos).contains("liberarPecas");
    }

    @Then("o comando de cancelar orçamento deve ter sido enviado")
    public void cancelarOrcamentoEnviado() {
        assertThat(commandPublisher.comandos).contains("cancelarOrcamento");
    }

    private UUID sagaId() {
        return sagaRepository.buscarPorOrdemId(ordem.getId()).orElseThrow().getId();
    }

    private static class InMemoryOrdemRepository implements OrdemServicoRepository {
        private final Map<UUID, OrdemServico> dados = new HashMap<>();

        @Override
        public OrdemServico salvar(OrdemServico ordemServico) {
            dados.put(ordemServico.getId(), ordemServico);
            return ordemServico;
        }

        @Override
        public Optional<OrdemServico> buscarPorId(UUID id) {
            return Optional.ofNullable(dados.get(id));
        }

        @Override
        public List<OrdemServico> listarTodas() {
            return List.copyOf(dados.values());
        }

        @Override
        public List<OrdemServico> buscarPorClienteId(UUID clienteId) {
            return List.of();
        }

        @Override
        public List<OrdemServico> buscarPorVeiculoId(UUID veiculoId) {
            return List.of();
        }

        @Override
        public List<OrdemServico> buscarPorStatus(String status) {
            return List.of();
        }

        @Override
        public void deletar(UUID id) {
            dados.remove(id);
        }

        @Override
        public ItemOrdemServico salvarItem(ItemOrdemServico item) {
            return item;
        }

        @Override
        public List<ItemOrdemServico> buscarItensPorOrdemServicoId(UUID ordemServicoId) {
            return List.of();
        }

        @Override
        public void deletarItem(UUID itemId) {
        }

        @Override
        public List<OrdemServico> buscarOrdensComTempoExecucao() {
            return List.of();
        }
    }

    private static class InMemorySagaRepository implements SagaRepository {
        private final Map<UUID, Saga> porOrdem = new HashMap<>();

        @Override
        public Saga salvar(Saga saga) {
            porOrdem.put(saga.getOrdemId(), saga);
            return saga;
        }

        @Override
        public Optional<Saga> buscarPorId(UUID id) {
            return porOrdem.values().stream().filter(s -> s.getId().equals(id)).findFirst();
        }

        @Override
        public Optional<Saga> buscarPorOrdemId(UUID ordemId) {
            return Optional.ofNullable(porOrdem.get(ordemId));
        }
    }

    private static class RecordingCommandPublisher implements CommandPublisher {
        private final Set<String> comandos = new HashSet<>();

        @Override
        public void gerarOrcamento(GerarOrcamentoCommand comando) {
            comandos.add("gerarOrcamento");
        }

        @Override
        public void enviarParaExecucao(EnviarExecucaoCommand comando) {
            comandos.add("enviarParaExecucao");
        }

        @Override
        public void gerarCobranca(GerarCobrancaCommand comando) {
            comandos.add("gerarCobranca");
        }

        @Override
        public void cancelarOrcamento(CancelarOrcamentoCommand comando) {
            comandos.add("cancelarOrcamento");
        }

        @Override
        public void liberarPecas(LiberarPecasCommand comando) {
            comandos.add("liberarPecas");
        }
    }
}
