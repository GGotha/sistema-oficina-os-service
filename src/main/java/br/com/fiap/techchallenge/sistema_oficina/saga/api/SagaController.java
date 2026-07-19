package br.com.fiap.techchallenge.sistema_oficina.saga.api;

import br.com.fiap.techchallenge.sistema_oficina.saga.domain.Saga;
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
@Tag(name = "Saga", description = "Rastreamento do fluxo distribuído da ordem de serviço")
public class SagaController {

    private final SagaRepository sagaRepository;

    public SagaController(SagaRepository sagaRepository) {
        this.sagaRepository = sagaRepository;
    }

    @GetMapping("/{ordemId}/saga")
    @Operation(summary = "Consulta a trilha do saga de uma ordem de serviço")
    public ResponseEntity<SagaResponseDTO> consultar(@PathVariable UUID ordemId) {
        return sagaRepository.buscarPorOrdemId(ordemId)
                .map(this::toResponse)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    private SagaResponseDTO toResponse(Saga saga) {
        return new SagaResponseDTO(
                saga.getId(),
                saga.getOrdemId(),
                saga.getPassoAtual().name(),
                saga.getStatus().name(),
                saga.getOrcamentoId(),
                saga.getExecucaoId(),
                saga.getPagamentoId(),
                saga.getMotivoFalha(),
                saga.getDtInicio(),
                saga.getDtAtualizacao(),
                saga.getHistorico().stream()
                        .map(passo -> new SagaResponseDTO.PassoDTO(passo.passo().name(), passo.timestamp(), passo.detalhe()))
                        .toList()
        );
    }
}
