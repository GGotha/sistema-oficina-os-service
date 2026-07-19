package br.com.fiap.techchallenge.sistema_oficina.saga.domain;

import java.util.Optional;
import java.util.UUID;

public interface SagaRepository {
    Saga salvar(Saga saga);
    Optional<Saga> buscarPorId(UUID id);
    Optional<Saga> buscarPorOrdemId(UUID ordemId);
}
