# OS Service — Ordem de Serviço e Orquestrador do Saga

Microsserviço responsável pelo ciclo de vida da ordem de serviço e pela
**orquestração do Saga** que coordena o fluxo distribuído entre os serviços de
orçamento/pagamento (billing) e execução.

![coverage](https://img.shields.io/badge/coverage-83%25-brightgreen)
![java](https://img.shields.io/badge/java-21-blue)
![spring boot](https://img.shields.io/badge/spring--boot-3.4.3-green)

## Responsabilidades

- Abertura da OS e cadastro de atendimento (clientes e veículos).
- Consulta de status e histórico da OS.
- Orquestração do Saga: emite comandos e reage aos eventos dos demais serviços,
  aplicando compensação (rollback) em caso de falha.

## Arquitetura

Clean Architecture + DDD, dividido em `domain`, `application`, `infra` e `api`.
O pacote `saga` concentra o orquestrador (máquina de estados persistida em
`saga_ordem_servico`).

- Banco: **PostgreSQL** (relacional).
- Mensageria: **RabbitMQ** (comandos e eventos do Saga, com DLQ).
- Comunicação síncrona: **REST + Resilience4j** (retry + circuit breaker) para
  consultar o orçamento no billing.
- Observabilidade: **Datadog APM** (agent embarcado no container).

### Fluxo do Saga (orquestrado)

```
abrir OS → gerar orçamento → aprovar → executar → cobrar → pagar → entregar
```

Compensações:
- Orçamento rejeitado → OS `CANCELADA`.
- Falha na execução → libera peças + cancela orçamento + OS `CANCELADA`.
- Pagamento recusado → OS permanece `AGUARDANDO_PAGAMENTO`, saga marcada `PAGAMENTO_PENDENTE` (tratado, sem rollback automático).

## Endpoints principais

| Método | Rota | Descrição |
|---|---|---|
| POST | `/api/ordens` | Abre a OS e inicia o Saga |
| GET | `/api/ordens/{id}` | Status e histórico da OS |
| GET | `/api/ordens?status=` | Lista OS por status |
| PATCH | `/api/ordens/{id}/status` | Atualiza status manualmente |
| GET | `/api/ordens/{id}/saga` | Trilha do Saga |
| GET | `/api/ordens/{id}/orcamento` | Consulta o orçamento no billing (REST resiliente) |
| POST | `/api/clientes`, `/api/veiculos` | Cadastro de atendimento |

Swagger UI: `http://localhost:8080/swagger-ui.html`

## Cobertura de testes

Cobertura de linhas em **83%** (mínimo de 80% exigido no build). O gate é
aplicado pelo JaCoCo no `mvn test`; se a cobertura cair abaixo de 80% o build
falha. Relatório gerado em `target/site/jacoco/index.html`.

Inclui testes unitários (domínio + orquestrador), teste de integração com
`MockMvc` do fluxo completo e um cenário **BDD (Cucumber)** cobrindo o fluxo
feliz e a compensação por falha na execução.

## Como executar

Local (perfil `dev`, banco H2 em memória):

```bash
./mvnw spring-boot:run
```

Testes com cobertura:

```bash
./mvnw test
```

Ambiente completo (todos os serviços + RabbitMQ + bancos) via
`docker-compose.fase4.yml` no repositório guarda-chuva.

## CI/CD

Pipeline em `.github/workflows/pipeline.yml`: testes com gate de cobertura →
análise de qualidade (SonarCloud) → build da imagem → push no ECR → deploy
automatizado no EKS (`kubectl rollout`).
