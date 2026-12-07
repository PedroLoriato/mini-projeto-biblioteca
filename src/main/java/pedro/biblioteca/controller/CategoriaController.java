package pedro.biblioteca.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NullMarked;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pedro.biblioteca.dto.categoria.CategoriaRequest;
import pedro.biblioteca.dto.categoria.CategoriaResponse;
import pedro.biblioteca.service.CategoriaService;
import pedro.biblioteca.util.UriUtil;

import java.net.URI;

@NullMarked
@Validated
@RestController
@RequestMapping("/categorias")
@RequiredArgsConstructor
public class CategoriaController {

    private final CategoriaService service;

    @PostMapping
    public ResponseEntity<CategoriaResponse> criar(@Valid @RequestBody CategoriaRequest request) {
        CategoriaResponse criada = service.criar(request);
        URI location = UriUtil.criarLocation(criada.id());

        return ResponseEntity.created(location).body(criada);
    }

    @GetMapping
    public ResponseEntity<PagedModel<CategoriaResponse>> listar(
            @PageableDefault(sort = "nome") Pageable pageable
    ) {
        return ResponseEntity.ok(new PagedModel<>(service.listar(pageable)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable @Positive Long id) {
        service.remover(id);
        return ResponseEntity.noContent().build();
    }
}
