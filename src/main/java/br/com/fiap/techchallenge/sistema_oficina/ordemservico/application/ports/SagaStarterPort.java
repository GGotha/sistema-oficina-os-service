package br.com.fiap.techchallenge.sistema_oficina.ordemservico.application.ports;

import br.com.fiap.techchallenge.sistema_oficina.ordemservico.domain.models.OrdemServico;

public interface SagaStarterPort {
    void iniciar(OrdemServico ordemServico);
}
