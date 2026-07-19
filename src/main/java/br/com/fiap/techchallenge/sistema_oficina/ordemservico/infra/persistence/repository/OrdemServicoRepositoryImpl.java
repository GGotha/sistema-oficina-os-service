package br.com.fiap.techchallenge.sistema_oficina.ordemservico.infra.persistence.repository;

import br.com.fiap.techchallenge.sistema_oficina.ordemservico.domain.models.ItemOrdemServico;
import br.com.fiap.techchallenge.sistema_oficina.ordemservico.domain.models.OrdemServico;
import br.com.fiap.techchallenge.sistema_oficina.ordemservico.domain.repository.OrdemServicoRepository;
import br.com.fiap.techchallenge.sistema_oficina.ordemservico.domain.valueobjects.TipoItemOS;
import br.com.fiap.techchallenge.sistema_oficina.ordemservico.infra.persistence.entity.ItemOrdemServicoJpaEntity;
import br.com.fiap.techchallenge.sistema_oficina.ordemservico.infra.persistence.entity.OrdemServicoJpaEntity;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class OrdemServicoRepositoryImpl implements OrdemServicoRepository {

    private final OrdemServicoJpaRepository ordemRepository;
    private final ItemOrdemServicoJpaRepository itemRepository;

    public OrdemServicoRepositoryImpl(OrdemServicoJpaRepository ordemRepository,
                                      ItemOrdemServicoJpaRepository itemRepository) {
        this.ordemRepository = ordemRepository;
        this.itemRepository = itemRepository;
    }

    @Override
    @Transactional
    public OrdemServico salvar(OrdemServico ordemServico) {
        ordemRepository.save(toEntity(ordemServico));
        itemRepository.deleteByOrdemServicoId(ordemServico.getId());
        ordemServico.getItens().forEach(item -> itemRepository.save(toItemEntity(item)));
        return buscarPorId(ordemServico.getId()).orElse(ordemServico);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<OrdemServico> buscarPorId(UUID id) {
        return ordemRepository.findById(id).map(this::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrdemServico> listarTodas() {
        return ordemRepository.findAll().stream().map(this::toDomain).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrdemServico> buscarPorClienteId(UUID clienteId) {
        return ordemRepository.findByClienteId(clienteId).stream().map(this::toDomain).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrdemServico> buscarPorVeiculoId(UUID veiculoId) {
        return ordemRepository.findByVeiculoId(veiculoId).stream().map(this::toDomain).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrdemServico> buscarPorStatus(String status) {
        return ordemRepository.findByStatus(status).stream().map(this::toDomain).toList();
    }

    @Override
    @Transactional
    public void deletar(UUID id) {
        itemRepository.deleteByOrdemServicoId(id);
        ordemRepository.deleteById(id);
    }

    @Override
    @Transactional
    public ItemOrdemServico salvarItem(ItemOrdemServico item) {
        itemRepository.save(toItemEntity(item));
        return item;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ItemOrdemServico> buscarItensPorOrdemServicoId(UUID ordemServicoId) {
        return itemRepository.findByOrdemServicoId(ordemServicoId).stream().map(this::toItemDomain).toList();
    }

    @Override
    @Transactional
    public void deletarItem(UUID itemId) {
        itemRepository.deleteById(itemId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrdemServico> buscarOrdensComTempoExecucao() {
        return ordemRepository.findByDtInicioExecucaoIsNotNullAndDtFimExecucaoIsNotNull()
                .stream().map(this::toDomain).toList();
    }

    private OrdemServicoJpaEntity toEntity(OrdemServico ordem) {
        return OrdemServicoJpaEntity.builder()
                .id(ordem.getId())
                .clienteId(ordem.getClienteId())
                .veiculoId(ordem.getVeiculoId())
                .descricao(ordem.getDescricao())
                .valorTotal(ordem.getValorTotal())
                .status(ordem.getStatus().getValor())
                .dtCriacao(ordem.getDtCriacao())
                .dtAtualizacao(ordem.getDtAtualizacao())
                .dtExclusao(ordem.getDtExclusao())
                .dtInicioExecucao(ordem.getDtInicioExecucao())
                .dtFimExecucao(ordem.getDtFimExecucao())
                .build();
    }

    private ItemOrdemServicoJpaEntity toItemEntity(ItemOrdemServico item) {
        return ItemOrdemServicoJpaEntity.builder()
                .id(item.getId())
                .ordemServicoId(item.getOrdemServicoId())
                .tipoItem(item.getTipoItem().name())
                .itemId(item.getItemId())
                .descricao(item.getDescricao())
                .quantidade(item.getQuantidade())
                .valorUnitario(item.getValorUnitario())
                .valorTotal(item.getValorTotal())
                .build();
    }

    private OrdemServico toDomain(OrdemServicoJpaEntity entity) {
        List<ItemOrdemServico> itens = itemRepository.findByOrdemServicoId(entity.getId())
                .stream().map(this::toItemDomain).toList();
        return OrdemServico.reconstituir(
                entity.getId(),
                entity.getClienteId(),
                entity.getVeiculoId(),
                entity.getDescricao(),
                entity.getValorTotal(),
                entity.getStatus(),
                entity.getDtCriacao(),
                entity.getDtAtualizacao(),
                entity.getDtExclusao(),
                entity.getDtInicioExecucao(),
                entity.getDtFimExecucao(),
                itens
        );
    }

    private ItemOrdemServico toItemDomain(ItemOrdemServicoJpaEntity entity) {
        return ItemOrdemServico.reconstituir(
                entity.getId(),
                entity.getOrdemServicoId(),
                TipoItemOS.valueOf(entity.getTipoItem()),
                entity.getItemId(),
                entity.getDescricao(),
                entity.getQuantidade(),
                entity.getValorUnitario()
        );
    }
}
