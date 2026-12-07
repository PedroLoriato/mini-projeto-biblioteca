package pedro.biblioteca.exception;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.TypeMismatchException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.core.PropertyReferenceException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.Clock;
import java.time.Instant;
import java.util.Arrays;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@NullMarked
@RestControllerAdvice
@RequiredArgsConstructor
public class TratadorGlobalDeErros extends ResponseEntityExceptionHandler {

    private static final String PROP_TIMESTAMP = "timestamp";
    private static final String PROP_ERROS = "erros";
    private static final String SEPARADOR_PROPRIEDADE = ".";
    private static final String SEPARADOR_MENSAGENS = "; ";
    private static final String SEPARADOR_ENUM = ", ";

    private static final Integer INDICE_INICIAL = 0;
    private static final Integer DESLOCAMENTO_APOS_SEPARADOR = 1;

    private final Clock clock;

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ProblemDetail tratarNaoEncontrado(RecursoNaoEncontradoException ex) {
        return criarProblemDetail(
                HttpStatus.NOT_FOUND,
                "Recurso não encontrado",
                ex.getMessage(),
                "recurso-nao-encontrado"
        );
    }

    @ExceptionHandler(ConflitoException.class)
    public ProblemDetail tratarConflito(ConflitoException ex) {
        return criarProblemDetail(
                HttpStatus.CONFLICT,
                "Conflito de dados",
                ex.getMessage(),
                "conflito"
        );
    }

    @ExceptionHandler(NegocioException.class)
    public ProblemDetail tratarNegocio(NegocioException ex) {
        return criarProblemDetail(
                HttpStatus.UNPROCESSABLE_CONTENT,
                "Regra de negócio violada",
                ex.getMessage(),
                "regra-negocio"
        );
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ProblemDetail tratarConcorrencia(ObjectOptimisticLockingFailureException ex) {
        log.warn("Conflito de concorrência otimista: {}", ex.getMessage());
        return criarProblemDetail(
                HttpStatus.CONFLICT,
                "Conflito de atualização concorrente",
                "O recurso foi modificado por outra operação simultânea. Atualize os dados e tente novamente.",
                "conflito-concorrencia"
        );
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail tratarIntegridadeDados(DataIntegrityViolationException ex) {
        log.warn("Violação de integridade no banco de dados: {}", ex.getMostSpecificCause().getMessage());
        return criarProblemDetail(
                HttpStatus.CONFLICT,
                "Violação de integridade de dados",
                "A operação viola uma restrição de unicidade, referência ou integridade dos dados.",
                "integridade-dados"
        );
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ProblemDetail tratarViolacaoConstraint(ConstraintViolationException ex) {
        Map<String, String> erros = ex.getConstraintViolations().stream()
                .collect(Collectors.toMap(
                        this::extrairNomeParametro,
                        ConstraintViolation::getMessage,
                        (primeira, segunda) -> primeira + SEPARADOR_MENSAGENS + segunda
                ));

        ProblemDetail problema = criarProblemDetail(
                HttpStatus.BAD_REQUEST,
                "Parâmetro inválido",
                "Um ou mais parâmetros da requisição são inválidos.",
                "parametro-invalido"
        );
        problema.setProperty(PROP_ERROS, erros);

        return problema;
    }

    @ExceptionHandler(PropertyReferenceException.class)
    public ProblemDetail tratarOrdenacaoInvalida(PropertyReferenceException ex) {
        String detalhe = "Propriedade de ordenação inválida: '%s'.".formatted(ex.getPropertyName());
        return criarProblemDetail(
                HttpStatus.BAD_REQUEST,
                "Ordenação inválida",
                detalhe,
                "ordenacao-invalida"
        );
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail tratarArgumentoInvalido(IllegalArgumentException ex) {
        return criarProblemDetail(
                HttpStatus.BAD_REQUEST,
                "Requisição inválida",
                Objects.requireNonNullElse(
                        ex.getMessage(),
                        "Argumento inválido informado na requisição."
                ),
                "requisicao-invalida"
        );
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request
    ) {
        Map<String, String> erros = ex.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        erro -> Objects.requireNonNullElse(erro.getDefaultMessage(), "inválido"),
                        (primeira, segunda) -> primeira + SEPARADOR_MENSAGENS + segunda
                ));

        ProblemDetail problema = criarProblemDetail(
                HttpStatus.BAD_REQUEST,
                "Erro de validação",
                "Um ou mais campos estão inválidos.",
                "validacao"
        );
        problema.setProperty(PROP_ERROS, erros);

        return ResponseEntity.badRequest().body(problema);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request
    ) {
        ProblemDetail problema = criarProblemDetail(
                HttpStatus.BAD_REQUEST,
                "Requisição malformada",
                "O corpo da requisição está ilegível, malformado ou contém valor incompatível com o tipo esperado.",
                "requisicao-malformada"
        );

        return ResponseEntity.badRequest().body(problema);
    }

    @Override
    protected ResponseEntity<Object> handleTypeMismatch(
            TypeMismatchException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request
    ) {
        String nomeParametro = (ex instanceof MethodArgumentTypeMismatchException mismatch)
                ? mismatch.getName()
                : Objects.requireNonNullElse(ex.getPropertyName(), "desconhecido");

        Object valorInvalido = ex.getValue();
        Class<?> tipoEsperado = ex.getRequiredType();

        String detalhe = (Objects.nonNull(tipoEsperado) && tipoEsperado.isEnum())
                ? formatarErroEnum(nomeParametro, valorInvalido, tipoEsperado)
                : "Valor inválido '%s' para o parâmetro '%s'.".formatted(valorInvalido, nomeParametro);

        ProblemDetail problema = criarProblemDetail(
                HttpStatus.BAD_REQUEST,
                "Parâmetro inválido",
                detalhe,
                "parametro-invalido"
        );

        return ResponseEntity.badRequest().body(problema);
    }

    @Override
    protected ResponseEntity<Object> createResponseEntity(
            @Nullable Object body,
            HttpHeaders headers,
            HttpStatusCode statusCode,
            WebRequest request
    ) {
        if (body instanceof ProblemDetail problema) {
            Map<String, Object> propriedades = problema.getProperties();
            if (Objects.isNull(propriedades) || !propriedades.containsKey(PROP_TIMESTAMP)) {
                problema.setProperty(PROP_TIMESTAMP, Instant.now(clock));
            }
        }
        return super.createResponseEntity(body, headers, statusCode, request);
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail tratarErroInesperado(Exception ex) {
        log.error("Erro inesperado não tratado", ex);
        return criarProblemDetail(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Erro interno do servidor",
                "Ocorreu um erro inesperado. Tente novamente mais tarde.",
                "erro-interno"
        );
    }

    private String formatarErroEnum(String nomeParametro, @Nullable Object valorInvalido, Class<?> tipoEnum) {
        String valoresAceitos = Arrays.stream(tipoEnum.getEnumConstants())
                .map(Object::toString)
                .collect(Collectors.joining(SEPARADOR_ENUM));

        return "Valor inválido '%s' para o parâmetro '%s'. Valores aceitos: [%s]."
                .formatted(valorInvalido, nomeParametro, valoresAceitos);
    }

    private String extrairNomeParametro(ConstraintViolation<?> violation) {
        String caminho = violation.getPropertyPath().toString();
        Integer ultimoPonto = caminho.lastIndexOf(SEPARADOR_PROPRIEDADE);

        return ultimoPonto >= INDICE_INICIAL
                ? caminho.substring(ultimoPonto + DESLOCAMENTO_APOS_SEPARADOR)
                : caminho;
    }

    private ProblemDetail criarProblemDetail(HttpStatus status, String title, String detail, String slug) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(status, detail);
        problema.setTitle(title);
        problema.setType(criarTipoErro(slug));
        problema.setProperty(PROP_TIMESTAMP, Instant.now(clock));
        return problema;
    }

    private URI criarTipoErro(String slug) {
        return ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/erros/{slug}")
                .buildAndExpand(slug)
                .toUri();
    }
}
