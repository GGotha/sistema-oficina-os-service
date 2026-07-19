package br.com.fiap.techchallenge.sistema_oficina.ordemservico.infra.persistence.repository;

import br.com.fiap.techchallenge.sistema_oficina.ordemservico.infra.persistence.entity.ItemOrdemServicoJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ItemOrdemServicoJpaRepository extends JpaRepository<ItemOrdemServicoJpaEntity, UUID> {
    List<ItemOrdemServicoJpaEntity> findByOrdemServicoId(UUID ordemServicoId);
    void deleteByOrdemServicoId(UUID ordemServicoId);
}
