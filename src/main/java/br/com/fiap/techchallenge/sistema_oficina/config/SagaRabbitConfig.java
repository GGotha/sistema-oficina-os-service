package br.com.fiap.techchallenge.sistema_oficina.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SagaRabbitConfig {

    public static final String EXCHANGE = "oficina.saga";
    public static final String DLX = "oficina.saga.dlx";

    public static final String OS_EVENTS_QUEUE = "os.events";
    public static final String OS_EVENTS_DLQ = "os.events.dlq";

    public static final String RK_GERAR_ORCAMENTO = "cmd.billing.gerar-orcamento";
    public static final String RK_GERAR_COBRANCA = "cmd.billing.gerar-cobranca";
    public static final String RK_CANCELAR_ORCAMENTO = "cmd.billing.cancelar-orcamento";
    public static final String RK_ENVIAR_EXECUCAO = "cmd.execution.enviar";
    public static final String RK_LIBERAR_PECAS = "cmd.execution.liberar-pecas";

    public static final String EVT_ORCAMENTO_GERADO = "evt.orcamento.gerado";
    public static final String EVT_ORCAMENTO_APROVADO = "evt.orcamento.aprovado";
    public static final String EVT_ORCAMENTO_REJEITADO = "evt.orcamento.rejeitado";
    public static final String EVT_EXECUCAO_FINALIZADA = "evt.execucao.finalizada";
    public static final String EVT_EXECUCAO_FALHOU = "evt.execucao.falhou";
    public static final String EVT_PAGAMENTO_CONFIRMADO = "evt.pagamento.confirmado";
    public static final String EVT_PAGAMENTO_RECUSADO = "evt.pagamento.recusado";

    @Bean
    TopicExchange sagaExchange() {
        return new TopicExchange(EXCHANGE, true, false);
    }

    @Bean
    TopicExchange sagaDlx() {
        return new TopicExchange(DLX, true, false);
    }

    @Bean
    Queue osEventsQueue() {
        return QueueBuilder.durable(OS_EVENTS_QUEUE)
                .withArgument("x-dead-letter-exchange", DLX)
                .withArgument("x-dead-letter-routing-key", OS_EVENTS_DLQ)
                .build();
    }

    @Bean
    Queue osEventsDlq() {
        return QueueBuilder.durable(OS_EVENTS_DLQ).build();
    }

    @Bean
    Binding osEventsBinding() {
        return BindingBuilder.bind(osEventsQueue()).to(sagaExchange()).with("evt.#");
    }

    @Bean
    Binding osEventsDlqBinding() {
        return BindingBuilder.bind(osEventsDlq()).to(sagaDlx()).with(OS_EVENTS_DLQ);
    }

    @Bean
    Jackson2JsonMessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory, Jackson2JsonMessageConverter converter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(converter);
        return template;
    }
}
