package br.com.fiap.techchallenge.sistema_oficina.ordemservico.api;

import br.com.fiap.techchallenge.sistema_oficina.saga.application.CommandPublisher;
import br.com.fiap.techchallenge.sistema_oficina.saga.application.SagaOrchestrator;
import br.com.fiap.techchallenge.sistema_oficina.saga.application.messages.OrcamentoGeradoEvent;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.math.BigDecimal;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
class OrdemServicoFluxoIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private SagaOrchestrator orchestrator;

    @MockBean
    private CommandPublisher commandPublisher;

    private MockMvc mockMvc() {
        return MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void fluxoCompletoDeOrdemDeServico() throws Exception {
        MockMvc mockMvc = mockMvc();

        String clienteJson = """
                {"nome":"João da Silva","email":"joao@teste.com","telefone":"11999998888","cpf":"11144477735"}
                """;
        String clienteResp = mockMvc.perform(post("/api/clientes").contentType(MediaType.APPLICATION_JSON).content(clienteJson))
                .andExpect(status().is2xxSuccessful())
                .andReturn().getResponse().getContentAsString();
        UUID clienteId = UUID.fromString(id(clienteResp));

        mockMvc.perform(get("/api/clientes/{id}", clienteId)).andExpect(status().isOk());
        mockMvc.perform(get("/api/clientes")).andExpect(status().isOk());

        String veiculoJson = String.format("""
                {"clienteId":"%s","placa":"ABC1D23","marca":"Toyota","modelo":"Corolla","ano":2020}
                """, clienteId);
        String veiculoResp = mockMvc.perform(post("/api/veiculos").contentType(MediaType.APPLICATION_JSON).content(veiculoJson))
                .andExpect(status().is2xxSuccessful())
                .andReturn().getResponse().getContentAsString();
        UUID veiculoId = UUID.fromString(id(veiculoResp));

        mockMvc.perform(get("/api/veiculos/{id}", veiculoId)).andExpect(status().isOk());

        String ordemJson = String.format("""
                {"clienteId":"%s","veiculoId":"%s","descricao":"Revisão dos 10 mil km","itens":[
                  {"tipoItem":"PECA","itemId":"%s","descricao":"Filtro de óleo","quantidade":1,"valorUnitario":45.90},
                  {"tipoItem":"SERVICO","itemId":"%s","descricao":"Mão de obra","quantidade":2,"valorUnitario":80.00}
                ]}
                """, clienteId, veiculoId, UUID.randomUUID(), UUID.randomUUID());
        String ordemResp = mockMvc.perform(post("/api/ordens").contentType(MediaType.APPLICATION_JSON).content(ordemJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("RECEBIDA"))
                .andExpect(jsonPath("$.itens.length()").value(2))
                .andExpect(jsonPath("$.valorTotal").value(205.90))
                .andReturn().getResponse().getContentAsString();
        UUID ordemId = UUID.fromString(id(ordemResp));

        verify(commandPublisher).gerarOrcamento(any());

        mockMvc.perform(get("/api/ordens/{id}", ordemId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RECEBIDA"));

        mockMvc.perform(get("/api/ordens").param("status", "RECEBIDA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        mockMvc.perform(get("/api/ordens")).andExpect(status().isOk());

        mockMvc.perform(get("/api/ordens/{id}/saga", ordemId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("EM_ANDAMENTO"))
                .andExpect(jsonPath("$.passoAtual").value("ORCAMENTO_SOLICITADO"))
                .andExpect(jsonPath("$.historico.length()").value(2));

        orchestrator.aoOrcamentoGerado(new OrcamentoGeradoEvent(UUID.randomUUID(), ordemId, UUID.randomUUID(), new BigDecimal("205.90")));

        mockMvc.perform(get("/api/ordens/{id}", ordemId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("AGUARDANDO_APROVACAO"));

        mockMvc.perform(get("/api/ordens/{id}/orcamento", ordemId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("INDISPONIVEL"));

        mockMvc.perform(get("/api/ordens/{id}/saga", ordemId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.passoAtual").value("AGUARDANDO_APROVACAO"));

        mockMvc.perform(get("/api/ordens/{id}", UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }

    private String id(String json) throws Exception {
        JsonNode node = objectMapper.readTree(json);
        return node.get("id").asText();
    }
}
