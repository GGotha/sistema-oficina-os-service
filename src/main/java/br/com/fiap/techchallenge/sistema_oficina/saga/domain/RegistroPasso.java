package br.com.fiap.techchallenge.sistema_oficina.saga.domain;

import java.time.LocalDateTime;

public record RegistroPasso(PassoSaga passo, LocalDateTime timestamp, String detalhe) {
}
