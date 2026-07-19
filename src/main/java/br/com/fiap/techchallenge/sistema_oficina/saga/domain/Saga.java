package br.com.fiap.techchallenge.sistema_oficina.saga.domain;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class Saga {

    private final UUID id;
    private final UUID ordemId;
    private PassoSaga passoAtual;
    private StatusSaga status;
    private UUID orcamentoId;
    private UUID execucaoId;
    private UUID pagamentoId;
    private String motivoFalha;
    private final LocalDateTime dtInicio;
    private LocalDateTime dtAtualizacao;
    private final List<RegistroPasso> historico;

    private Saga(UUID id, UUID ordemId, PassoSaga passoAtual, StatusSaga status,
                 UUID orcamentoId, UUID execucaoId, UUID pagamentoId, String motivoFalha,
                 LocalDateTime dtInicio, LocalDateTime dtAtualizacao, List<RegistroPasso> historico) {
        this.id = Objects.requireNonNull(id, "id é obrigatório");
        this.ordemId = Objects.requireNonNull(ordemId, "ordemId é obrigatório");
        this.passoAtual = passoAtual;
        this.status = status;
        this.orcamentoId = orcamentoId;
        this.execucaoId = execucaoId;
        this.pagamentoId = pagamentoId;
        this.motivoFalha = motivoFalha;
        this.dtInicio = dtInicio;
        this.dtAtualizacao = dtAtualizacao;
        this.historico = historico != null ? new ArrayList<>(historico) : new ArrayList<>();
    }

    public static Saga iniciar(UUID ordemId) {
        LocalDateTime agora = LocalDateTime.now();
        Saga saga = new Saga(UUID.randomUUID(), ordemId, PassoSaga.INICIADA, StatusSaga.EM_ANDAMENTO,
                null, null, null, null, agora, agora, new ArrayList<>());
        saga.historico.add(new RegistroPasso(PassoSaga.INICIADA, agora, "Saga iniciada"));
        return saga;
    }

    public static Saga reconstituir(UUID id, UUID ordemId, PassoSaga passoAtual, StatusSaga status,
                                    UUID orcamentoId, UUID execucaoId, UUID pagamentoId, String motivoFalha,
                                    LocalDateTime dtInicio, LocalDateTime dtAtualizacao,
                                    List<RegistroPasso> historico) {
        return new Saga(id, ordemId, passoAtual, status, orcamentoId, execucaoId, pagamentoId,
                motivoFalha, dtInicio, dtAtualizacao, historico);
    }

    public void avancar(PassoSaga passo, String detalhe) {
        garantirEmAndamento();
        this.passoAtual = passo;
        registrar(passo, detalhe);
    }

    public void marcarPagamentoPendente(String motivo) {
        garantirEmAndamento();
        this.passoAtual = PassoSaga.PAGAMENTO_PENDENTE;
        this.motivoFalha = motivo;
        registrar(PassoSaga.PAGAMENTO_PENDENTE, motivo);
    }

    public void concluir() {
        garantirEmAndamento();
        this.status = StatusSaga.CONCLUIDO;
        this.passoAtual = PassoSaga.CONCLUIDA;
        registrar(PassoSaga.CONCLUIDA, "Saga concluída com sucesso");
    }

    public void compensar(String motivo) {
        this.status = StatusSaga.COMPENSADO;
        this.passoAtual = PassoSaga.CANCELADA;
        this.motivoFalha = motivo;
        registrar(PassoSaga.CANCELADA, motivo);
    }

    public void definirOrcamento(UUID orcamentoId) {
        this.orcamentoId = orcamentoId;
    }

    public void definirExecucao(UUID execucaoId) {
        this.execucaoId = execucaoId;
    }

    public void definirPagamento(UUID pagamentoId) {
        this.pagamentoId = pagamentoId;
    }

    public boolean isEmAndamento() {
        return StatusSaga.EM_ANDAMENTO.equals(status);
    }

    private void garantirEmAndamento() {
        if (!isEmAndamento()) {
            throw new IllegalStateException("Saga não está em andamento: " + status);
        }
    }

    private void registrar(PassoSaga passo, String detalhe) {
        LocalDateTime agora = LocalDateTime.now();
        this.dtAtualizacao = agora;
        this.historico.add(new RegistroPasso(passo, agora, detalhe));
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrdemId() {
        return ordemId;
    }

    public PassoSaga getPassoAtual() {
        return passoAtual;
    }

    public StatusSaga getStatus() {
        return status;
    }

    public UUID getOrcamentoId() {
        return orcamentoId;
    }

    public UUID getExecucaoId() {
        return execucaoId;
    }

    public UUID getPagamentoId() {
        return pagamentoId;
    }

    public String getMotivoFalha() {
        return motivoFalha;
    }

    public LocalDateTime getDtInicio() {
        return dtInicio;
    }

    public LocalDateTime getDtAtualizacao() {
        return dtAtualizacao;
    }

    public List<RegistroPasso> getHistorico() {
        return Collections.unmodifiableList(historico);
    }
}
