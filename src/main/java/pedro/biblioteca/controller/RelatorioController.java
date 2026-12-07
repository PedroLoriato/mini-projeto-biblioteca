package pedro.biblioteca.controller;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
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

    private static final String LIMITE_PADRAO = "5";
    private static final int LIMITE_MINIMO = 1;
    private static final int LIMITE_MAXIMO = 100;

    private final RelatorioService service;

    @GetMapping("/livros-mais-emprestados")
    public ResponseEntity<List<LivroRanking>> buscarLivrosMaisEmprestados(
            @RequestParam(defaultValue = LIMITE_PADRAO) @Min(LIMITE_MINIMO) @Max(LIMITE_MAXIMO) Integer limite
    ) {
        return ResponseEntity.ok(service.buscarMaisEmprestados(limite));
    }
}
