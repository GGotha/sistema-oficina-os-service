package br.com.fiap.techchallenge.sistema_oficina.ordemservico.api;

import br.com.fiap.techchallenge.sistema_oficina.ordemservico.application.dtos.AtualizarStatusRequestDTO;
import br.com.fiap.techchallenge.sistema_oficina.ordemservico.application.dtos.CriarOrdemServicoRequestDTO;
import br.com.fiap.techchallenge.sistema_oficina.ordemservico.application.dtos.OrdemServicoResponseDTO;
import br.com.fiap.techchallenge.sistema_oficina.ordemservico.application.mapper.OrdemServicoMapper;
import br.com.fiap.techchallenge.sistema_oficina.ordemservico.application.usecases.AtualizarStatusOrdemServicoUseCase;
import br.com.fiap.techchallenge.sistema_oficina.ordemservico.application.usecases.BuscarOrdemServicoPorIdUseCase;
import br.com.fiap.techchallenge.sistema_oficina.ordemservico.application.usecases.CriarOrdemServicoUseCase;
import br.com.fiap.techchallenge.sistema_oficina.ordemservico.application.usecases.ListarOrdensServicoUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/ordens")
@Tag(name = "Ordens de Serviço", description = "Gestão de ordens de serviço e orquestração do fluxo")
public class OrdemServicoController {

    private final CriarOrdemServicoUseCase criarUseCase;
    private final BuscarOrdemServicoPorIdUseCase buscarUseCase;
    private final ListarOrdensServicoUseCase listarUseCase;
    private final AtualizarStatusOrdemServicoUseCase atualizarStatusUseCase;

    public OrdemServicoController(CriarOrdemServicoUseCase criarUseCase,
                                  BuscarOrdemServicoPorIdUseCase buscarUseCase,
                                  ListarOrdensServicoUseCase listarUseCase,
                                  AtualizarStatusOrdemServicoUseCase atualizarStatusUseCase) {
        this.criarUseCase = criarUseCase;
        this.buscarUseCase = buscarUseCase;
        this.listarUseCase = listarUseCase;
        this.atualizarStatusUseCase = atualizarStatusUseCase;
    }

    @PostMapping
    @Operation(summary = "Abre uma nova ordem de serviço e inicia o saga")
    public ResponseEntity<OrdemServicoResponseDTO> criar(@Valid @RequestBody CriarOrdemServicoRequestDTO request) {
        OrdemServicoResponseDTO body = OrdemServicoMapper.toResponse(criarUseCase.executar(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulta status e histórico de uma ordem de serviço")
    public ResponseEntity<OrdemServicoResponseDTO> buscar(@PathVariable UUID id) {
        return ResponseEntity.ok(OrdemServicoMapper.toResponse(buscarUseCase.executar(id)));
    }

    @GetMapping
    @Operation(summary = "Lista ordens de serviço, opcionalmente por status")
    public ResponseEntity<List<OrdemServicoResponseDTO>> listar(@RequestParam(required = false) String status) {
        List<OrdemServicoResponseDTO> body = (status == null ? listarUseCase.executar()
                : listarUseCase.executarPorStatus(status.trim().toUpperCase()))
                .stream().map(OrdemServicoMapper::toResponse).toList();
        return ResponseEntity.ok(body);
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Atualiza manualmente o status de uma ordem de serviço")
    public ResponseEntity<OrdemServicoResponseDTO> atualizarStatus(@PathVariable UUID id,
                                                                   @Valid @RequestBody AtualizarStatusRequestDTO request) {
        OrdemServicoResponseDTO body = OrdemServicoMapper.toResponse(atualizarStatusUseCase.executar(id, request.status()));
        return ResponseEntity.ok(body);
    }
}
