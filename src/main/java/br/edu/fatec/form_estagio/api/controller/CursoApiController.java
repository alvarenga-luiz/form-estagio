package br.edu.fatec.form_estagio.api.controller;

import br.edu.fatec.form_estagio.dto.DadosAtualizacaoCurso;
import br.edu.fatec.form_estagio.dto.DadosCadastroCurso;
import br.edu.fatec.form_estagio.dto.DadosListagemCurso;
import br.edu.fatec.form_estagio.model.Curso;
import br.edu.fatec.form_estagio.service.CursoService;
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
@RequestMapping("/api/v1/cursos")
@RequiredArgsConstructor
@Tag(name = "Cursos", description = "API para gerenciamento de cursos")
public class CursoApiController {

    private final CursoService cursoService;

    @GetMapping
    @Operation(summary = "Listar cursos (com filtro opcional por termo)")
    public ResponseEntity<List<DadosListagemCurso>> listar(
            @Parameter(description = "Nome do curso ou coordenador") @RequestParam(required = false) String termo) {
        return ResponseEntity.ok(cursoService.listar(termo));
    }

    @GetMapping("/paginado")
    @Operation(summary = "Listar cursos com paginação")
    public ResponseEntity<Page<DadosListagemCurso>> listarPaginado(
            @PageableDefault(size = 10, sort = "nome", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok(cursoService.listarPaginado(pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar curso por ID")
    public ResponseEntity<DadosListagemCurso> buscarPorId(
            @Parameter(description = "ID do curso") @PathVariable Long id) {
        return ResponseEntity.ok(new DadosListagemCurso(cursoService.buscarPorId(id)));
    }

    @PostMapping
    @Operation(summary = "Criar um novo curso")
    public ResponseEntity<DadosListagemCurso> criar(
            @RequestHeader("X-API-KEY") String apiKey,
            @Valid @RequestBody DadosCadastroCurso dados) {
        Curso salvo = cursoService.criar(dados);
        return ResponseEntity.status(HttpStatus.CREATED).body(new DadosListagemCurso(salvo));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar um curso existente")
    public ResponseEntity<DadosListagemCurso> atualizar(
            @Parameter(description = "ID do curso") @PathVariable Long id,
            @Valid @RequestBody DadosAtualizacaoCurso dados) {
        DadosAtualizacaoCurso dadosComId = new DadosAtualizacaoCurso(id, dados.nome(), dados.coordenador());
        Curso atualizado = cursoService.atualizar(dadosComId);
        return ResponseEntity.ok(new DadosListagemCurso(atualizado));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Deletar um curso")
    public ResponseEntity<Void> deletar(
            @Parameter(description = "ID do curso") @PathVariable Long id) {
        cursoService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}