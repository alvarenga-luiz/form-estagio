package br.edu.fatec.form_estagio.api.controller;

import br.edu.fatec.form_estagio.dto.DadosAtualizacaoContrato;
import br.edu.fatec.form_estagio.dto.DadosCadastroContrato;
import br.edu.fatec.form_estagio.dto.DadosListagemContrato;
import br.edu.fatec.form_estagio.model.Contrato;
import br.edu.fatec.form_estagio.service.ContratoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/contratos")
@RequiredArgsConstructor
@Tag(name = "Contratos", description = "API para gerenciamento de contratos de estágio")
public class ContratoApiController {

    private final ContratoService contratoService;

    @GetMapping
    @Operation(summary = "Listar contratos (filtros opcionais por RA e razão social)")
    public ResponseEntity<List<DadosListagemContrato>> listar(
            @Parameter(description = "RA do aluno") @RequestParam(required = false) String ra,
            @Parameter(description = "Razão social da empresa") @RequestParam(required = false) String razaoSocial) {
        return ResponseEntity.ok(contratoService.listar(ra, razaoSocial));
    }

    @GetMapping("/paginado")
    @Operation(summary = "Listar contratos com paginação")
    public ResponseEntity<Page<DadosListagemContrato>> listarPaginado(
            @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok(contratoService.listarPaginado(pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar contrato por ID")
    public ResponseEntity<DadosListagemContrato> buscarPorId(
            @Parameter(description = "ID do contrato") @PathVariable Long id) {
        return ResponseEntity.ok(new DadosListagemContrato(contratoService.buscarPorId(id)));
    }

    @PostMapping
    @Operation(summary = "Criar um novo contrato")
    public ResponseEntity<DadosListagemContrato> criar(
            @RequestHeader("X-API-KEY") String apiKey,
            @Valid @RequestBody DadosCadastroContrato dados) {
        Contrato salvo = contratoService.criar(dados);
        return ResponseEntity.status(HttpStatus.CREATED).body(new DadosListagemContrato(salvo));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar um contrato existente")
    public ResponseEntity<DadosListagemContrato> atualizar(
            @Parameter(description = "ID do contrato") @PathVariable Long id,
            @Valid @RequestBody DadosAtualizacaoContrato dados) {
        DadosAtualizacaoContrato dadosComId = new DadosAtualizacaoContrato(
                id,
                dados.dataInicio(),
                dados.dataFim(),
                dados.cargaHoraria(),
                dados.areaEstagio(),
                dados.descFuncao(),
                dados.supervisor(),
                dados.cargoSupervisor(),
                dados.status()
        );
        Contrato atualizado = contratoService.atualizar(dadosComId);
        return ResponseEntity.ok(new DadosListagemContrato(atualizado));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Deletar um contrato")
    public ResponseEntity<Void> deletar(
            @Parameter(description = "ID do contrato") @PathVariable Long id) {
        contratoService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}