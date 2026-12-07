package pedro.biblioteca.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pedro.biblioteca.dto.emprestimo.EmprestimoRequest;
import pedro.biblioteca.dto.emprestimo.EmprestimoResponse;
import pedro.biblioteca.entity.enums.StatusEmprestimo;
import pedro.biblioteca.service.EmprestimoService;
import pedro.biblioteca.util.UriUtil;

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
        URI location = UriUtil.criarLocation(criado.id());

        return ResponseEntity.created(location).body(criado);
    }

    @GetMapping
    public ResponseEntity<PagedModel<EmprestimoResponse>> listar(
            @RequestParam(required = false) @Positive @Nullable Long leitorId,
            @RequestParam(required = false) @Nullable StatusEmprestimo status,
            @PageableDefault(
                    sort = "dataEmprestimo",
                    direction = Sort.Direction.DESC
            ) Pageable pageable
    ) {
        return ResponseEntity.ok(new PagedModel<>(service.listar(leitorId, status, pageable)));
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
    public ResponseEntity<PagedModel<EmprestimoResponse>> listarAtrasados(
            @PageableDefault(
                    sort = "dataPrevistaDevolucao",
                    direction = Sort.Direction.ASC
            ) Pageable pageable
    ) {
        return ResponseEntity.ok(new PagedModel<>(service.listarAtrasados(pageable)));
    }
}
