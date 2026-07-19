package br.com.fiap.techchallenge.sistema_oficina.saga.infra.messaging;

import br.com.fiap.techchallenge.sistema_oficina.config.SagaRabbitConfig;
import br.com.fiap.techchallenge.sistema_oficina.saga.application.CommandPublisher;
import br.com.fiap.techchallenge.sistema_oficina.saga.application.messages.CancelarOrcamentoCommand;
import br.com.fiap.techchallenge.sistema_oficina.saga.application.messages.EnviarExecucaoCommand;
import br.com.fiap.techchallenge.sistema_oficina.saga.application.messages.GerarCobrancaCommand;
import br.com.fiap.techchallenge.sistema_oficina.saga.application.messages.GerarOrcamentoCommand;
import br.com.fiap.techchallenge.sistema_oficina.saga.application.messages.LiberarPecasCommand;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class RabbitCommandPublisher implements CommandPublisher {

    private final RabbitTemplate rabbitTemplate;

    public RabbitCommandPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @Override
    public void gerarOrcamento(GerarOrcamentoCommand comando) {
        rabbitTemplate.convertAndSend(SagaRabbitConfig.EXCHANGE, SagaRabbitConfig.RK_GERAR_ORCAMENTO, comando);
    }

    @Override
    public void enviarParaExecucao(EnviarExecucaoCommand comando) {
        rabbitTemplate.convertAndSend(SagaRabbitConfig.EXCHANGE, SagaRabbitConfig.RK_ENVIAR_EXECUCAO, comando);
    }

    @Override
    public void gerarCobranca(GerarCobrancaCommand comando) {
        rabbitTemplate.convertAndSend(SagaRabbitConfig.EXCHANGE, SagaRabbitConfig.RK_GERAR_COBRANCA, comando);
    }

    @Override
    public void cancelarOrcamento(CancelarOrcamentoCommand comando) {
        rabbitTemplate.convertAndSend(SagaRabbitConfig.EXCHANGE, SagaRabbitConfig.RK_CANCELAR_ORCAMENTO, comando);
    }

    @Override
    public void liberarPecas(LiberarPecasCommand comando) {
        rabbitTemplate.convertAndSend(SagaRabbitConfig.EXCHANGE, SagaRabbitConfig.RK_LIBERAR_PECAS, comando);
    }
}
