package br.com.fiap.techchallenge.sistema_oficina.saga.api;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record SagaResponseDTO(
        UUID sagaId,
        UUID ordemId,
        String passoAtual,
        String status,
        UUID orcamentoId,
        UUID execucaoId,
        UUID pagamentoId,
        String motivoFalha,
        LocalDateTime dtInicio,
        LocalDateTime dtAtualizacao,
        List<PassoDTO> historico
) {
    public record PassoDTO(String passo, LocalDateTime timestamp, String detalhe) {
    }
}
