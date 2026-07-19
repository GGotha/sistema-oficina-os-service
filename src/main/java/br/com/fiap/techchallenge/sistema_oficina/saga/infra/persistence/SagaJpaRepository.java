package br.com.fiap.techchallenge.sistema_oficina.saga.infra.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SagaJpaRepository extends JpaRepository<SagaJpaEntity, UUID> {
    Optional<SagaJpaEntity> findByOrdemId(UUID ordemId);
}
