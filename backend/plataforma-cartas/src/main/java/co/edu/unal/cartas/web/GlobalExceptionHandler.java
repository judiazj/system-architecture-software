package co.edu.unal.cartas.web;

import co.edu.unal.cartas.web.dto.ErrorApi;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.stream.Collectors;

/** Manejo centralizado de errores en español, accionables y sin detalles internos (CC-07, H3). */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorApi> manejarArgumentoInvalido(
            IllegalArgumentException ex, HttpServletRequest request) {
        return responder(HttpStatus.BAD_REQUEST, "Solicitud inválida", ex.getMessage(), request);
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErrorApi> manejarEstadoInvalido(
            IllegalStateException ex, HttpServletRequest request) {
        return responder(HttpStatus.CONFLICT, "Conflicto de estado", ex.getMessage(), request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorApi> manejarValidacion(
            MethodArgumentNotValidException ex, HttpServletRequest request) {
        String detalle = ex.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .collect(Collectors.joining("; "));
        return responder(HttpStatus.BAD_REQUEST, "Datos de entrada inválidos", detalle, request);
    }

    private ResponseEntity<ErrorApi> responder(
            HttpStatus status, String error, String mensaje, HttpServletRequest request) {
        ErrorApi body = new ErrorApi(status.value(), error, mensaje, request.getRequestURI(), Instant.now());
        return ResponseEntity.status(status).body(body);
    }
}
