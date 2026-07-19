package br.com.fiap.techchallenge.sistema_oficina.saga.infra.messaging;

import br.com.fiap.techchallenge.sistema_oficina.config.SagaRabbitConfig;
import br.com.fiap.techchallenge.sistema_oficina.saga.application.messages.CancelarOrcamentoCommand;
import br.com.fiap.techchallenge.sistema_oficina.saga.application.messages.EnviarExecucaoCommand;
import br.com.fiap.techchallenge.sistema_oficina.saga.application.messages.GerarCobrancaCommand;
import br.com.fiap.techchallenge.sistema_oficina.saga.application.messages.GerarOrcamentoCommand;
import br.com.fiap.techchallenge.sistema_oficina.saga.application.messages.LiberarPecasCommand;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class RabbitCommandPublisherTest {

    private RabbitTemplate rabbitTemplate;
    private RabbitCommandPublisher publisher;

    @BeforeEach
    void setUp() {
        rabbitTemplate = mock(RabbitTemplate.class);
        publisher = new RabbitCommandPublisher(rabbitTemplate);
    }

    @Test
    void devePublicarComandoDeGerarOrcamento() {
        GerarOrcamentoCommand cmd = new GerarOrcamentoCommand(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), List.of());
        publisher.gerarOrcamento(cmd);
        verify(rabbitTemplate).convertAndSend(SagaRabbitConfig.EXCHANGE, SagaRabbitConfig.RK_GERAR_ORCAMENTO, cmd);
    }

    @Test
    void devePublicarComandoDeEnviarExecucao() {
        EnviarExecucaoCommand cmd = new EnviarExecucaoCommand(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), List.of());
        publisher.enviarParaExecucao(cmd);
        verify(rabbitTemplate).convertAndSend(SagaRabbitConfig.EXCHANGE, SagaRabbitConfig.RK_ENVIAR_EXECUCAO, cmd);
    }

    @Test
    void devePublicarComandoDeGerarCobranca() {
        GerarCobrancaCommand cmd = new GerarCobrancaCommand(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), BigDecimal.TEN);
        publisher.gerarCobranca(cmd);
        verify(rabbitTemplate).convertAndSend(SagaRabbitConfig.EXCHANGE, SagaRabbitConfig.RK_GERAR_COBRANCA, cmd);
    }

    @Test
    void devePublicarComandoDeCancelarOrcamento() {
        CancelarOrcamentoCommand cmd = new CancelarOrcamentoCommand(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID());
        publisher.cancelarOrcamento(cmd);
        verify(rabbitTemplate).convertAndSend(SagaRabbitConfig.EXCHANGE, SagaRabbitConfig.RK_CANCELAR_ORCAMENTO, cmd);
    }

    @Test
    void devePublicarComandoDeLiberarPecas() {
        LiberarPecasCommand cmd = new LiberarPecasCommand(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID());
        publisher.liberarPecas(cmd);
        verify(rabbitTemplate).convertAndSend(SagaRabbitConfig.EXCHANGE, SagaRabbitConfig.RK_LIBERAR_PECAS, cmd);
    }
}
