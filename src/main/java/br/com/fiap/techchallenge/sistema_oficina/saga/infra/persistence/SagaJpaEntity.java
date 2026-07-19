package br.com.fiap.techchallenge.sistema_oficina.saga.infra.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "saga_ordem_servico")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SagaJpaEntity {

    @Id
    private UUID id;

    @Column(name = "ordem_id", nullable = false)
    private UUID ordemId;

    @Column(name = "passo_atual", nullable = false, length = 40)
    private String passoAtual;

    @Column(nullable = false, length = 20)
    private String status;

    @Column(name = "orcamento_id")
    private UUID orcamentoId;

    @Column(name = "execucao_id")
    private UUID execucaoId;

    @Column(name = "pagamento_id")
    private UUID pagamentoId;

    @Column(name = "motivo_falha", length = 500)
    private String motivoFalha;

    @Column(name = "dt_inicio", nullable = false)
    private LocalDateTime dtInicio;

    @Column(name = "dt_atualizacao", nullable = false)
    private LocalDateTime dtAtualizacao;

    @Column(name = "historico_json", columnDefinition = "text")
    private String historicoJson;
}
