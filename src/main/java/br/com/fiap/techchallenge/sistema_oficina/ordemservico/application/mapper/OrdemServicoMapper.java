package br.com.fiap.techchallenge.sistema_oficina.ordemservico.application.mapper;

import br.com.fiap.techchallenge.sistema_oficina.ordemservico.application.dtos.ItemOrdemServicoResponseDTO;
import br.com.fiap.techchallenge.sistema_oficina.ordemservico.application.dtos.OrdemServicoResponseDTO;
import br.com.fiap.techchallenge.sistema_oficina.ordemservico.domain.models.ItemOrdemServico;
import br.com.fiap.techchallenge.sistema_oficina.ordemservico.domain.models.OrdemServico;

import java.util.List;

public final class OrdemServicoMapper {

    private OrdemServicoMapper() {
    }

    public static OrdemServicoResponseDTO toResponse(OrdemServico ordem) {
        List<ItemOrdemServicoResponseDTO> itens = ordem.getItens().stream()
                .map(OrdemServicoMapper::toItemResponse)
                .toList();
        return new OrdemServicoResponseDTO(
                ordem.getId(),
                ordem.getClienteId(),
                ordem.getVeiculoId(),
                ordem.getDescricao(),
                ordem.getValorTotal(),
                ordem.getStatus().getValor(),
                ordem.getStatus().getDescricao(),
                ordem.getDtCriacao(),
                ordem.getDtAtualizacao(),
                ordem.getDtInicioExecucao(),
                ordem.getDtFimExecucao(),
                itens
        );
    }

    public static ItemOrdemServicoResponseDTO toItemResponse(ItemOrdemServico item) {
        return new ItemOrdemServicoResponseDTO(
                item.getId(),
                item.getTipoItem().name(),
                item.getItemId(),
                item.getDescricao(),
                item.getQuantidade(),
                item.getValorUnitario(),
                item.getValorTotal()
        );
    }
}
