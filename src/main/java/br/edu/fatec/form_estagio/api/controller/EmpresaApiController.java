package br.edu.fatec.form_estagio.api.controller;

import br.edu.fatec.form_estagio.dto.DadosAtualizacaoEmpresa;
import br.edu.fatec.form_estagio.dto.DadosCadastroEmpresa;
import br.edu.fatec.form_estagio.dto.DadosListagemEmpresa;
import br.edu.fatec.form_estagio.model.Empresa;
import br.edu.fatec.form_estagio.service.EmpresaService;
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
@RequestMapping("/api/v1/empresas")
@RequiredArgsConstructor
@Tag(name = "Empresas", description = "API para gerenciamento de empresas")
public class EmpresaApiController {

    private final EmpresaService empresaService;

    @GetMapping
    @Operation(summary = "Listar empresas (com filtro opcional por razão social)")
    public ResponseEntity<List<DadosListagemEmpresa>> listar(
            @Parameter(description = "Razão social para filtro") @RequestParam(required = false) String termo) {
        return ResponseEntity.ok(empresaService.listar(termo));
    }

    @GetMapping("/paginado")
    @Operation(summary = "Listar empresas com paginação")
    public ResponseEntity<Page<DadosListagemEmpresa>> listarPaginado(
            @PageableDefault(size = 10, sort = "razaoSocial", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok(empresaService.listarPaginado(pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar empresa por ID")
    public ResponseEntity<DadosListagemEmpresa> buscarPorId(
            @Parameter(description = "ID da empresa") @PathVariable Long id) {
        return ResponseEntity.ok(new DadosListagemEmpresa(empresaService.buscarPorId(id)));
    }

    @PostMapping
    @Operation(summary = "Criar uma nova empresa")
    public ResponseEntity<DadosListagemEmpresa> criar(
            @RequestHeader("X-API-KEY") String apiKey,
            @Valid @RequestBody DadosCadastroEmpresa dados) {
        Empresa salva = empresaService.criar(dados);
        return ResponseEntity.status(HttpStatus.CREATED).body(new DadosListagemEmpresa(salva));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar uma empresa existente")
    public ResponseEntity<DadosListagemEmpresa> atualizar(
            @Parameter(description = "ID da empresa") @PathVariable Long id,
            @Valid @RequestBody DadosAtualizacaoEmpresa dados) {
        DadosAtualizacaoEmpresa dadosComId = new DadosAtualizacaoEmpresa(
                id,
                dados.razaoSocial(),
                dados.areaAtuacao(),
                dados.endereco(),
                dados.cidade(),
                dados.cep(),
                dados.email(),
                dados.site(),
                dados.telefone(),
                dados.nomeContato(),
                dados.cargoContato(),
                dados.areaDepartamento(),
                dados.linkedin()
        );
        Empresa atualizada = empresaService.atualizar(dadosComId);
        return ResponseEntity.ok(new DadosListagemEmpresa(atualizada));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Deletar uma empresa")
    public ResponseEntity<Void> deletar(
            @Parameter(description = "ID da empresa") @PathVariable Long id) {
        empresaService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}