package io.github.springsearchkit.rest.exception;

import co.elastic.clients.elasticsearch._types.ElasticsearchException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.io.IOException;
import java.net.URI;
import java.time.Instant;

/**
 * Global exception handler untuk REST API.
 *
 * <p>Mengembalikan error response yang konsisten sesuai FR-09.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail handleBadArgument(IllegalArgumentException ex) {
        return createProblem(HttpStatus.BAD_REQUEST, "SSK-VALIDATION-001", ex.getMessage());
    }

    @ExceptionHandler(ElasticsearchException.class)
    public ProblemDetail handleElasticsearch(ElasticsearchException ex) {
        return createProblem(HttpStatus.BAD_REQUEST, "SSK-ES-001", "Elasticsearch error: " + ex.getMessage());
    }

    @ExceptionHandler(IOException.class)
    public ProblemDetail handleIo(IOException ex) {
        String message = ex.getMessage();
        if (message != null && message.contains("Connection refused")) {
            return createProblem(HttpStatus.SERVICE_UNAVAILABLE, "SSK-CLUSTER-001", "Elasticsearch cluster unavailable");
        }
        return createProblem(HttpStatus.INTERNAL_SERVER_ERROR, "SSK-INTERNAL-001", ex.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleGeneral(Exception ex) {
        return createProblem(HttpStatus.INTERNAL_SERVER_ERROR, "SSK-INTERNAL-002", "Internal server error");
    }

    private ProblemDetail createProblem(HttpStatus status, String code, String message) {
        ProblemDetail pd = ProblemDetail.forStatus(status);
        pd.setTitle(code);
        pd.setDetail(message);
        pd.setProperty("timestamp", Instant.now().toString());
        return pd;
    }
}
