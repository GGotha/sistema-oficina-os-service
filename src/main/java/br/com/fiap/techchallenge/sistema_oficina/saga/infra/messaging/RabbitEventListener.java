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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class RabbitEventListener {

    private static final Logger log = LoggerFactory.getLogger(RabbitEventListener.class);

    private final SagaOrchestrator orchestrator;
    private final ObjectMapper objectMapper;

    public RabbitEventListener(SagaOrchestrator orchestrator, ObjectMapper objectMapper) {
        this.orchestrator = orchestrator;
        this.objectMapper = objectMapper;
    }

    @RabbitListener(queues = SagaRabbitConfig.OS_EVENTS_QUEUE)
    public void aoReceberEvento(Message message) throws IOException {
        String routingKey = message.getMessageProperties().getReceivedRoutingKey();
        byte[] body = message.getBody();
        switch (routingKey) {
            case SagaRabbitConfig.EVT_ORCAMENTO_GERADO ->
                    orchestrator.aoOrcamentoGerado(objectMapper.readValue(body, OrcamentoGeradoEvent.class));
            case SagaRabbitConfig.EVT_ORCAMENTO_APROVADO ->
                    orchestrator.aoOrcamentoAprovado(objectMapper.readValue(body, OrcamentoAprovadoEvent.class));
            case SagaRabbitConfig.EVT_ORCAMENTO_REJEITADO ->
                    orchestrator.aoOrcamentoRejeitado(objectMapper.readValue(body, OrcamentoRejeitadoEvent.class));
            case SagaRabbitConfig.EVT_EXECUCAO_FINALIZADA ->
                    orchestrator.aoExecucaoFinalizada(objectMapper.readValue(body, ExecucaoFinalizadaEvent.class));
            case SagaRabbitConfig.EVT_EXECUCAO_FALHOU ->
                    orchestrator.aoExecucaoFalhou(objectMapper.readValue(body, ExecucaoFalhouEvent.class));
            case SagaRabbitConfig.EVT_PAGAMENTO_CONFIRMADO ->
                    orchestrator.aoPagamentoConfirmado(objectMapper.readValue(body, PagamentoConfirmadoEvent.class));
            case SagaRabbitConfig.EVT_PAGAMENTO_RECUSADO ->
                    orchestrator.aoPagamentoRecusado(objectMapper.readValue(body, PagamentoRecusadoEvent.class));
            default -> log.warn("Evento com routing key não tratada: {}", routingKey);
        }
    }
}
