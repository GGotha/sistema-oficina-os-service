package br.com.fiap.techchallenge.sistema_oficina.saga.infra.messaging;

import br.com.fiap.techchallenge.sistema_oficina.config.SagaRabbitConfig;
import br.com.fiap.techchallenge.sistema_oficina.saga.application.SagaOrchestrator;
import br.com.fiap.techchallenge.sistema_oficina.saga.application.messages.ExecucaoFalhouEvent;
import br.com.fiap.techchallenge.sistema_oficina.saga.application.messages.ExecucaoFinalizadaEvent;
import br.com.fiap.techchallenge.sistema_oficina.saga.application.messages.OrcamentoAprovadoEvent;
import br.com.fiap.techchallenge.sistema_oficina.saga.application.messages.OrcamentoGeradoEvent;
import br.com.fiap.techchallenge.sistema_oficina.saga.application.messages.OrcamentoRejeitadoEvent;
import br.com.fiap.techchallenge.sistema_oficina.saga.application.messages.PagamentoConfirmadoEvent;
import br.com.fiap.techchallenge.sistema_oficina.saga.application.messages.PagamentoRecusadoEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;

import java.math.BigDecimal;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

class RabbitEventListenerTest {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private SagaOrchestrator orchestrator;
    private RabbitEventListener listener;

    @BeforeEach
    void setUp() {
        orchestrator = mock(SagaOrchestrator.class);
        listener = new RabbitEventListener(orchestrator, objectMapper);
    }

    private Message mensagem(String routingKey, Object payload) throws Exception {
        MessageProperties props = new MessageProperties();
        props.setReceivedRoutingKey(routingKey);
        return new Message(objectMapper.writeValueAsBytes(payload), props);
    }

    @Test
    void deveRotearOrcamentoGerado() throws Exception {
        listener.aoReceberEvento(mensagem(SagaRabbitConfig.EVT_ORCAMENTO_GERADO,
                new OrcamentoGeradoEvent(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), BigDecimal.TEN)));
        verify(orchestrator).aoOrcamentoGerado(any());
    }

    @Test
    void deveRotearOrcamentoAprovado() throws Exception {
        listener.aoReceberEvento(mensagem(SagaRabbitConfig.EVT_ORCAMENTO_APROVADO,
                new OrcamentoAprovadoEvent(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID())));
        verify(orchestrator).aoOrcamentoAprovado(any());
    }

    @Test
    void deveRotearOrcamentoRejeitado() throws Exception {
        listener.aoReceberEvento(mensagem(SagaRabbitConfig.EVT_ORCAMENTO_REJEITADO,
                new OrcamentoRejeitadoEvent(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID())));
        verify(orchestrator).aoOrcamentoRejeitado(any());
    }

    @Test
    void deveRotearExecucaoFinalizada() throws Exception {
        listener.aoReceberEvento(mensagem(SagaRabbitConfig.EVT_EXECUCAO_FINALIZADA,
                new ExecucaoFinalizadaEvent(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID())));
        verify(orchestrator).aoExecucaoFinalizada(any());
    }

    @Test
    void deveRotearExecucaoFalhou() throws Exception {
        listener.aoReceberEvento(mensagem(SagaRabbitConfig.EVT_EXECUCAO_FALHOU,
                new ExecucaoFalhouEvent(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), "motivo")));
        verify(orchestrator).aoExecucaoFalhou(any());
    }

    @Test
    void deveRotearPagamentoConfirmado() throws Exception {
        listener.aoReceberEvento(mensagem(SagaRabbitConfig.EVT_PAGAMENTO_CONFIRMADO,
                new PagamentoConfirmadoEvent(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID())));
        verify(orchestrator).aoPagamentoConfirmado(any());
    }

    @Test
    void deveRotearPagamentoRecusado() throws Exception {
        listener.aoReceberEvento(mensagem(SagaRabbitConfig.EVT_PAGAMENTO_RECUSADO,
                new PagamentoRecusadoEvent(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), "motivo")));
        verify(orchestrator).aoPagamentoRecusado(any());
    }

    @Test
    void deveIgnorarRoutingKeyDesconhecida() throws Exception {
        listener.aoReceberEvento(mensagem("evt.desconhecido", "{}"));
        verifyNoInteractions(orchestrator);
    }
}
