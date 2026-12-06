package pedro.biblioteca.controller;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NullMarked;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pedro.biblioteca.dto.relatorio.LivroRanking;
import pedro.biblioteca.service.RelatorioService;

import java.util.List;

@NullMarked
@Validated
@RestController
@RequestMapping("/relatorios")
@RequiredArgsConstructor
public class RelatorioController {

    private final RelatorioService service;

    @GetMapping("/livros-mais-emprestados")
    public ResponseEntity<List<LivroRanking>> buscarLivrosMaisEmprestados(
            @RequestParam(defaultValue = "5") @Positive @Min(1) @Max(100) Integer limite
    ) {
        return ResponseEntity.ok(service.buscarMaisEmprestados(limite));
    }
}