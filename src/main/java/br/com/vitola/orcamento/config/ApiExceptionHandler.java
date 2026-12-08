package br.com.vitola.orcamento.config;

import br.com.vitola.orcamento.transacao.RecursoNaoEncontradoException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(RecursoNaoEncontradoException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, Object> naoEncontrado(RecursoNaoEncontradoException e) {
        return Map.of("timestamp", Instant.now(), "status", 404, "erro", e.getMessage());
    }

    @ExceptionHandler({IllegalArgumentException.class, MethodArgumentNotValidException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> requisicaoInvalida(Exception e) {
        String mensagem = e instanceof MethodArgumentNotValidException validation
                ? validation.getBindingResult().getFieldErrors().stream()
                    .map(error -> error.getField() + ": " + error.getDefaultMessage()).findFirst().orElse("Dados inválidos.")
                : e.getMessage();
        return Map.of("timestamp", Instant.now(), "status", 400, "erro", mensagem == null ? "Dados inválidos." : mensagem);
    }

    @ExceptionHandler(IllegalStateException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public Map<String, Object> servicoIndisponivel(IllegalStateException e) {
        return Map.of("timestamp", Instant.now(), "status", 503, "erro", e.getMessage());
    }
}
