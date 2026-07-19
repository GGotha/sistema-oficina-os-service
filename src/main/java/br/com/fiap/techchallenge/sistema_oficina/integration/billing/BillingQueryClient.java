package br.com.fiap.techchallenge.sistema_oficina.integration.billing;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.UUID;

@Component
public class BillingQueryClient {

    private static final Logger log = LoggerFactory.getLogger(BillingQueryClient.class);

    private final RestClient billingRestClient;

    public BillingQueryClient(RestClient billingRestClient) {
        this.billingRestClient = billingRestClient;
    }

    @Retry(name = "billing")
    @CircuitBreaker(name = "billing", fallbackMethod = "indisponivel")
    public OrcamentoView consultarOrcamento(UUID orcamentoId) {
        return billingRestClient.get()
                .uri("/api/orcamentos/{id}", orcamentoId)
                .retrieve()
                .body(OrcamentoView.class);
    }

    private OrcamentoView indisponivel(UUID orcamentoId, Throwable throwable) {
        log.warn("Billing indisponível ao consultar orçamento {}: {}", orcamentoId, throwable.getMessage());
        return new OrcamentoView(orcamentoId, "INDISPONIVEL", null);
    }
}
