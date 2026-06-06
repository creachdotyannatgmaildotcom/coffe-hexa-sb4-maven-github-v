package org.formation.adapter.in.web;


import java.util.HashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Piège à connaître, vérifié sur Spring Framework 7 :
 * si quelqu'un active `spring.mvc.problemdetails.enabled=true`, le `ProblemDetailsExceptionHandler` intégré
 * prend la main sur les exceptions natives comme `MethodArgumentNotValidException` et ce handler est silencieusement ignoré,
 * sauf à ajouter `@Order(Ordered.HIGHEST_PRECEDENCE)` sur la classe. Par défaut la propriété est `false`, donc ce code fonctionne.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        problem.setTitle("Validation failed");

        Map<String, String> errors = new HashMap<>();
        for (FieldError fe : ex.getBindingResult().getFieldErrors()) {
            errors.put(fe.getField(),
                    fe.getDefaultMessage() != null ? fe.getDefaultMessage() : "invalid");
        }
        problem.setProperty("errors", errors);
        return problem;
    }
}