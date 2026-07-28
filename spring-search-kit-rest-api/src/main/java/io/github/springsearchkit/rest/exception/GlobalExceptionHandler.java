package io.github.springsearchkit.rest.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.io.IOException;
import java.time.Instant;

/**
 * Global exception handler untuk REST API.
 *
 * <p>Mengembalikan error response yang konsisten sesuai FR-09.
 * Error detail log ke logger, response hanya berisi pesan generik yang aman.</p>
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail handleBadArgument(IllegalArgumentException ex) {
        log.warn("Validation error: {}", ex.getMessage());
        return createProblem(HttpStatus.BAD_REQUEST, "SSK-VALIDATION-001", ex.getMessage());
    }

    @ExceptionHandler(IllegalStateException.class)
    public ProblemDetail handleIllegalState(IllegalStateException ex) {
        log.warn("Illegal state: {}", ex.getMessage());
        return createProblem(HttpStatus.CONFLICT, "SSK-STATE-001", ex.getMessage());
    }

    @ExceptionHandler(IOException.class)
    public ProblemDetail handleIo(IOException ex) {
        String msg = ex.getMessage();
        log.error("IO error: {}", msg, ex);
        if (msg != null && msg.contains("Connection refused")) {
            return createProblem(HttpStatus.SERVICE_UNAVAILABLE, "SSK-CLUSTER-001",
                    "Cannot connect to Elasticsearch. Please check if the cluster is running.");
        }
        if (msg != null && msg.contains("Timeout")) {
            return createProblem(HttpStatus.GATEWAY_TIMEOUT, "SSK-TIMEOUT-001",
                    "Request to Elasticsearch timed out.");
        }
        return createProblem(HttpStatus.INTERNAL_SERVER_ERROR, "SSK-INTERNAL-001",
                "An internal server error occurred. Please try again later.");
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleGeneral(Exception ex) {
        log.error("Unhandled exception: {}", ex.getMessage(), ex);
        return createProblem(HttpStatus.INTERNAL_SERVER_ERROR, "SSK-INTERNAL-002",
                "An unexpected error occurred. Please contact support.");
    }

    private ProblemDetail createProblem(HttpStatus status, String code, String message) {
        ProblemDetail pd = ProblemDetail.forStatus(status);
        pd.setTitle(code);
        pd.setDetail(message);
        pd.setProperty("timestamp", Instant.now().toString());
        return pd;
    }
}
