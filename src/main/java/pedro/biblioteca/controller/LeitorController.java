package pedro.biblioteca.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pedro.biblioteca.dto.leitor.LeitorRequest;
import pedro.biblioteca.dto.leitor.LeitorResponse;
import pedro.biblioteca.dto.leitor.LeitorStatusRequest;
import pedro.biblioteca.entity.enums.TipoLeitor;
import pedro.biblioteca.service.LeitorService;
import pedro.biblioteca.util.UriUtil;

import java.net.URI;

@NullMarked
@Validated
@RestController
@RequestMapping("/leitores")
@RequiredArgsConstructor
public class LeitorController {

    private final LeitorService service;

    @PostMapping
    public ResponseEntity<LeitorResponse> criar(@Valid @RequestBody LeitorRequest request) {
        LeitorResponse criado = service.criar(request);
        URI location = UriUtil.criarLocation(criado.id());

        return ResponseEntity.created(location).body(criado);
    }

    @GetMapping
    public ResponseEntity<PagedModel<LeitorResponse>> listar(
            @RequestParam(required = false) @Nullable String nome,
            @RequestParam(required = false) @Nullable TipoLeitor tipo,
            @RequestParam(required = false) @Nullable Boolean ativo,
            @PageableDefault(sort = "nome") Pageable pageable
    ) {
        return ResponseEntity.ok(new PagedModel<>(service.listar(nome, tipo, ativo, pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<LeitorResponse> buscar(@PathVariable @Positive Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<LeitorResponse> atualizar(
            @PathVariable @Positive Long id,
            @Valid @RequestBody LeitorRequest request
    ) {
        return ResponseEntity.ok(service.atualizar(id, request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Void> atualizarStatus(
            @PathVariable @Positive Long id,
            @Valid @RequestBody LeitorStatusRequest request
    ) {
        service.atualizarStatus(id, request.ativo());
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable @Positive Long id) {
        service.remover(id);
        return ResponseEntity.noContent().build();
    }
}
