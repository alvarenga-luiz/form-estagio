package br.edu.fatec.form_estagio.api.controller;

import br.edu.fatec.form_estagio.dto.DadosAtualizacaoEscola;
import br.edu.fatec.form_estagio.dto.DadosCadastroEscola;
import br.edu.fatec.form_estagio.dto.DadosListagemEscola;
import br.edu.fatec.form_estagio.model.Escola;
import br.edu.fatec.form_estagio.service.EscolaService;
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
@RequestMapping("/api/v1/escolas")
@RequiredArgsConstructor
@Tag(name = "Escolas", description = "API para gerenciamento de escolas")
public class EscolaApiController {

    private final EscolaService escolaService;

    @GetMapping
    @Operation(summary = "Listar escolas (com filtro opcional por nome)")
    public ResponseEntity<List<DadosListagemEscola>> listar(
            @Parameter(description = "Nome da escola para filtro") @RequestParam(required = false) String termo) {
        return ResponseEntity.ok(escolaService.listar(termo));
    }

    @GetMapping("/paginado")
    @Operation(summary = "Listar escolas com paginação")
    public ResponseEntity<Page<DadosListagemEscola>> listarPaginado(
            @PageableDefault(size = 10, sort = "nome", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok(escolaService.listarPaginado(pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar escola por ID")
    public ResponseEntity<DadosListagemEscola> buscarPorId(
            @Parameter(description = "ID da escola") @PathVariable Long id) {
        return ResponseEntity.ok(new DadosListagemEscola(escolaService.buscarPorId(id)));
    }

    @PostMapping
    @Operation(summary = "Criar uma nova escola")
    public ResponseEntity<DadosListagemEscola> criar(
            @RequestHeader("X-API-KEY") String apiKey,
            @Valid @RequestBody DadosCadastroEscola dados) {
        Escola salva = escolaService.criar(dados);
        return ResponseEntity.status(HttpStatus.CREATED).body(new DadosListagemEscola(salva));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar uma escola existente")
    public ResponseEntity<DadosListagemEscola> atualizar(
            @Parameter(description = "ID da escola") @PathVariable Long id,
            @Valid @RequestBody DadosAtualizacaoEscola dados) {
        DadosAtualizacaoEscola dadosComId = new DadosAtualizacaoEscola(
                id,
                dados.nome(),
                dados.cep(),
                dados.rua(),
                dados.numero()
        );
        Escola atualizada = escolaService.atualizar(dadosComId);
        return ResponseEntity.ok(new DadosListagemEscola(atualizada));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Deletar uma escola")
    public ResponseEntity<Void> deletar(
            @Parameter(description = "ID da escola") @PathVariable Long id) {
        escolaService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}