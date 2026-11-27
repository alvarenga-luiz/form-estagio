package br.edu.fatec.form_estagio.api.controller;

import br.edu.fatec.form_estagio.dto.DadosAtualizacaoAluno;
import br.edu.fatec.form_estagio.dto.DadosCadastroAluno;
import br.edu.fatec.form_estagio.dto.DadosListagemAluno;
import br.edu.fatec.form_estagio.model.Aluno;
import br.edu.fatec.form_estagio.service.AlunoService;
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
@RequestMapping("/api/v1/alunos")
@RequiredArgsConstructor
@Tag(name = "Alunos", description = "API para gerenciamento de alunos")
public class AlunoApiController {

    private final AlunoService alunoService;

    @GetMapping
    @Operation(summary = "Listar alunos (com filtro opcional por termo)")
    public ResponseEntity<List<DadosListagemAluno>> listar(
            @Parameter(description = "Nome ou RA para filtro") @RequestParam(required = false) String termo) {
        return ResponseEntity.ok(alunoService.listar(termo));
    }

    @GetMapping("/paginado")
    @Operation(summary = "Listar alunos com paginação")
    public ResponseEntity<Page<DadosListagemAluno>> listarPaginado(
            @PageableDefault(size = 10, sort = "nome", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok(alunoService.listarPaginado(pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar aluno por ID")
    public ResponseEntity<DadosListagemAluno> buscarPorId(
            @Parameter(description = "ID do aluno") @PathVariable Long id) {
        Aluno aluno = alunoService.buscarPorId(id);
        return ResponseEntity.ok(new DadosListagemAluno(aluno));
    }

    @PostMapping
    @Operation(summary = "Criar um novo aluno")
    public ResponseEntity<DadosListagemAluno> criar(
            @RequestHeader("X-API-KEY") String apiKey,
            @Valid @RequestBody DadosCadastroAluno dados) {
        Aluno salvo = alunoService.criar(dados);
        return ResponseEntity.status(HttpStatus.CREATED).body(new DadosListagemAluno(salvo));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar um aluno existente")
    public ResponseEntity<DadosListagemAluno> atualizar(
            @Parameter(description = "ID do aluno") @PathVariable Long id,
            @Valid @RequestBody DadosAtualizacaoAluno dados) {
        DadosAtualizacaoAluno dadosComId = new DadosAtualizacaoAluno(
                id,
                dados.ra(),
                dados.nome(),
                dados.email(),
                dados.contato(),
                dados.cep(),
                dados.dataNascimento(),
                dados.dataIngresso(),
                dados.idCurso(),
                dados.idEscola(),
                dados.tipoEnsino()
        );
        Aluno atualizado = alunoService.atualizar(dadosComId);
        return ResponseEntity.ok(new DadosListagemAluno(atualizado));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Deletar um aluno")
    public ResponseEntity<Void> deletar(
            @Parameter(description = "ID do aluno") @PathVariable Long id) {
        alunoService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}