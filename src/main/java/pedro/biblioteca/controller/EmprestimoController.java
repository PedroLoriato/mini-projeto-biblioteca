package pedro.biblioteca.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pedro.biblioteca.dto.emprestimo.EmprestimoRequest;
import pedro.biblioteca.dto.emprestimo.EmprestimoResponse;
import pedro.biblioteca.entity.enums.StatusEmprestimo;
import pedro.biblioteca.service.EmprestimoService;

import java.net.URI;

@NullMarked
@Validated
@RestController
@RequestMapping("/emprestimos")
@RequiredArgsConstructor
public class EmprestimoController {

    private final EmprestimoService service;

    @PostMapping
    public ResponseEntity<EmprestimoResponse> criar(@Valid @RequestBody EmprestimoRequest request) {
        EmprestimoResponse criado = service.realizarEmprestimo(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(criado.id())
                .toUri();

        return ResponseEntity.created(location).body(criado);
    }

    @GetMapping
    public ResponseEntity<Page<EmprestimoResponse>> listar(
            @RequestParam(required = false) @Positive @Nullable Long leitorId,
            @RequestParam(required = false) @Nullable StatusEmprestimo status,
            Pageable pageable
    ) {
        return ResponseEntity.ok(service.listar(leitorId, status, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<EmprestimoResponse> buscar(@PathVariable @Positive Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @PostMapping("/{id}/devolucao")
    public ResponseEntity<EmprestimoResponse> devolver(@PathVariable @Positive Long id) {
        return ResponseEntity.ok(service.registrarDevolucao(id));
    }

    @GetMapping("/atrasados")
    public ResponseEntity<Page<EmprestimoResponse>> listarAtrasados(Pageable pageable) {
        return ResponseEntity.ok(service.listarAtrasados(pageable));
    }
}