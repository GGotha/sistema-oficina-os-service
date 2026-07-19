package br.com.fiap.techchallenge.sistema_oficina.integration.billing;

import br.com.fiap.techchallenge.sistema_oficina.saga.domain.SagaRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/ordens")
@Tag(name = "Consulta de Orçamento", description = "Consulta síncrona ao billing com resiliência")
public class ConsultaOrcamentoController {

    private final SagaRepository sagaRepository;
    private final BillingQueryClient billingQueryClient;

    public ConsultaOrcamentoController(SagaRepository sagaRepository, BillingQueryClient billingQueryClient) {
        this.sagaRepository = sagaRepository;
        this.billingQueryClient = billingQueryClient;
    }

    @GetMapping("/{ordemId}/orcamento")
    @Operation(summary = "Consulta o orçamento da ordem no billing via REST (retry + circuit breaker)")
    public ResponseEntity<OrcamentoView> consultar(@PathVariable UUID ordemId) {
        return sagaRepository.buscarPorOrdemId(ordemId)
                .map(saga -> saga.getOrcamentoId())
                .map(billingQueryClient::consultarOrcamento)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
