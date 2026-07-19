package br.com.fiap.techchallenge.sistema_oficina.saga.infra.persistence;

import br.com.fiap.techchallenge.sistema_oficina.saga.domain.PassoSaga;
import br.com.fiap.techchallenge.sistema_oficina.saga.domain.RegistroPasso;
import br.com.fiap.techchallenge.sistema_oficina.saga.domain.Saga;
import br.com.fiap.techchallenge.sistema_oficina.saga.domain.SagaRepository;
import br.com.fiap.techchallenge.sistema_oficina.saga.domain.StatusSaga;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class SagaRepositoryImpl implements SagaRepository {

    private final SagaJpaRepository jpaRepository;
    private final ObjectMapper objectMapper;

    public SagaRepositoryImpl(SagaJpaRepository jpaRepository, ObjectMapper objectMapper) {
        this.jpaRepository = jpaRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    public Saga salvar(Saga saga) {
        jpaRepository.save(toEntity(saga));
        return saga;
    }

    @Override
    public Optional<Saga> buscarPorId(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<Saga> buscarPorOrdemId(UUID ordemId) {
        return jpaRepository.findByOrdemId(ordemId).map(this::toDomain);
    }

    private SagaJpaEntity toEntity(Saga saga) {
        return SagaJpaEntity.builder()
                .id(saga.getId())
                .ordemId(saga.getOrdemId())
                .passoAtual(saga.getPassoAtual().name())
                .status(saga.getStatus().name())
                .orcamentoId(saga.getOrcamentoId())
                .execucaoId(saga.getExecucaoId())
                .pagamentoId(saga.getPagamentoId())
                .motivoFalha(saga.getMotivoFalha())
                .dtInicio(saga.getDtInicio())
                .dtAtualizacao(saga.getDtAtualizacao())
                .historicoJson(serializarHistorico(saga.getHistorico()))
                .build();
    }

    private Saga toDomain(SagaJpaEntity entity) {
        return Saga.reconstituir(
                entity.getId(),
                entity.getOrdemId(),
                PassoSaga.valueOf(entity.getPassoAtual()),
                StatusSaga.valueOf(entity.getStatus()),
                entity.getOrcamentoId(),
                entity.getExecucaoId(),
                entity.getPagamentoId(),
                entity.getMotivoFalha(),
                entity.getDtInicio(),
                entity.getDtAtualizacao(),
                desserializarHistorico(entity.getHistoricoJson())
        );
    }

    private String serializarHistorico(List<RegistroPasso> historico) {
        try {
            return objectMapper.writeValueAsString(historico);
        } catch (Exception e) {
            throw new IllegalStateException("Falha ao serializar histórico da saga", e);
        }
    }

    private List<RegistroPasso> desserializarHistorico(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<List<RegistroPasso>>() {
            });
        } catch (Exception e) {
            throw new IllegalStateException("Falha ao desserializar histórico da saga", e);
        }
    }
}
