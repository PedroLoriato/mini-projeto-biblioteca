package pedro.biblioteca.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pedro.biblioteca.dto.autor.AutorRequest;
import pedro.biblioteca.dto.autor.AutorResponse;
import pedro.biblioteca.service.AutorService;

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
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(criado.id())
                .toUri();

        return ResponseEntity.created(location).body(criado);
    }

    @GetMapping
    public ResponseEntity<Page<AutorResponse>> listar(
            @RequestParam(required = false) @Nullable String nome,
            Pageable pageable
    ) {
        return ResponseEntity.ok(service.listar(nome, pageable));
    }
}