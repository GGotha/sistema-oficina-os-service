package br.com.fiap.techchallenge.sistema_oficina.ordemservico.infra.persistence.repository;

import br.com.fiap.techchallenge.sistema_oficina.ordemservico.infra.persistence.entity.OrdemServicoJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface OrdemServicoJpaRepository extends JpaRepository<OrdemServicoJpaEntity, UUID> {
    List<OrdemServicoJpaEntity> findByClienteId(UUID clienteId);
    List<OrdemServicoJpaEntity> findByVeiculoId(UUID veiculoId);
    List<OrdemServicoJpaEntity> findByStatus(String status);
    List<OrdemServicoJpaEntity> findByDtInicioExecucaoIsNotNullAndDtFimExecucaoIsNotNull();
}
