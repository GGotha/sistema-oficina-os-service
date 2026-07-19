package br.com.fiap.techchallenge.sistema_oficina.saga.application;

import br.com.fiap.techchallenge.sistema_oficina.saga.application.messages.CancelarOrcamentoCommand;
import br.com.fiap.techchallenge.sistema_oficina.saga.application.messages.EnviarExecucaoCommand;
import br.com.fiap.techchallenge.sistema_oficina.saga.application.messages.GerarCobrancaCommand;
import br.com.fiap.techchallenge.sistema_oficina.saga.application.messages.GerarOrcamentoCommand;
import br.com.fiap.techchallenge.sistema_oficina.saga.application.messages.LiberarPecasCommand;

public interface CommandPublisher {
    void gerarOrcamento(GerarOrcamentoCommand comando);
    void enviarParaExecucao(EnviarExecucaoCommand comando);
    void gerarCobranca(GerarCobrancaCommand comando);
    void cancelarOrcamento(CancelarOrcamentoCommand comando);
    void liberarPecas(LiberarPecasCommand comando);
}
