package pedro.biblioteca.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pedro.biblioteca.dto.autor.AutorRequest;
import pedro.biblioteca.dto.autor.AutorResponse;
import pedro.biblioteca.service.AutorService;
import pedro.biblioteca.util.UriUtil;

import java.net.URI;

@NullMarked
@Validated
@RestController
@RequestMapping("/autores")
@RequiredArgsConstructor
public class AutorController {

    private final AutorService service;

    @PostMapping
    public ResponseEntity<AutorResponse> criar(@Valid @RequestBody AutorRequest request) {
        AutorResponse criado = service.criar(request);
        URI location = UriUtil.criarLocation(criado.id());

        return ResponseEntity.created(location).body(criado);
    }

    @GetMapping
    public ResponseEntity<PagedModel<AutorResponse>> listar(
            @RequestParam(required = false) @Nullable String nome,
            @PageableDefault(sort = "nome") Pageable pageable
    ) {
        return ResponseEntity.ok(new PagedModel<>(service.listar(nome, pageable)));
    }
}
