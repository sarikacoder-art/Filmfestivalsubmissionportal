
package edu.sst.filmfestivalsubmissionportal.exception;

import edu.sst.filmfestivalsubmissionportal.dto.ErrorResponse;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;

import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger =
            LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private ErrorResponse createErrorResponse(
            HttpStatusCode status,
            String message,
            HttpServletRequest request,
            Map<String, String> errors) {

        return new ErrorResponse(
                status.value(),
                message,
                request.getRequestURI(),
                errors
        );
    }

    // 404 - Filmmaker profile or owner not found
    @ExceptionHandler(FilmmakerProfileNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleFilmmakerProfileNotFound(
            FilmmakerProfileNotFoundException ex,
            HttpServletRequest request) {

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                createErrorResponse(
                        HttpStatus.NOT_FOUND,
                        ex.getMessage(),
                        request,
                        new LinkedHashMap<>()
                )
        );
    }

    // 404 - Film entry not found
    @ExceptionHandler(FilmEntryNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleFilmEntryNotFound(
            FilmEntryNotFoundException ex,
            HttpServletRequest request) {

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                createErrorResponse(
                        HttpStatus.NOT_FOUND,
                        ex.getMessage(),
                        request,
                        new LinkedHashMap<>()
                )
        );
    }

    // 409 - Duplicate filmmaker email
    @ExceptionHandler(DuplicateFilmmakerProfileEmailException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateFilmmakerProfileEmail(
            DuplicateFilmmakerProfileEmailException ex,
            HttpServletRequest request) {

        return ResponseEntity.status(HttpStatus.CONFLICT).body(
                createErrorResponse(
                        HttpStatus.CONFLICT,
                        ex.getMessage(),
                        request,
                        new LinkedHashMap<>()
                )
        );
    }

    // 400 - Custom invalid request
    @ExceptionHandler(InvalidRequestException.class)
    public ResponseEntity<ErrorResponse> handleInvalidRequest(
            InvalidRequestException ex,
            HttpServletRequest request) {

        return ResponseEntity.badRequest().body(
                createErrorResponse(
                        HttpStatus.BAD_REQUEST,
                        ex.getMessage(),
                        request,
                        new LinkedHashMap<>()
                )
        );
    }

    // 400 - Request body validation errors
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleBodyValidation(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {

        Map<String, String> errors = new LinkedHashMap<>();

        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            errors.putIfAbsent(
                    error.getField(),
                    error.getDefaultMessage()
            );
        }

        return ResponseEntity.badRequest().body(
                createErrorResponse(
                        HttpStatus.BAD_REQUEST,
                        "Validation failed",
                        request,
                        errors
                )
        );
    }

    // 400 - Path variable and query parameter validation errors
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleParameterValidation(
            ConstraintViolationException ex,
            HttpServletRequest request) {

        Map<String, String> errors = new LinkedHashMap<>();

        for (ConstraintViolation<?> violation : ex.getConstraintViolations()) {
            errors.putIfAbsent(
                    violation.getPropertyPath().toString(),
                    violation.getMessage()
            );
        }

        return ResponseEntity.badRequest().body(
                createErrorResponse(
                        HttpStatus.BAD_REQUEST,
                        "Parameter validation failed",
                        request,
                        errors
                )
        );
    }

    // 400 - Spring MVC method validation errors
    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ErrorResponse> handleHandlerMethodValidation(
            HandlerMethodValidationException ex,
            HttpServletRequest request) {

        Map<String, String> errors = new LinkedHashMap<>();

        return ResponseEntity.badRequest().body(
                createErrorResponse(
                        HttpStatus.BAD_REQUEST,
                        "Parameter validation failed",
                        request,
                        errors
                )
        );
    }

    // 400 - Malformed JSON or unreadable request body
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleMalformedRequest(
            HttpMessageNotReadableException ex,
            HttpServletRequest request) {

        return ResponseEntity.badRequest().body(
                createErrorResponse(
                        HttpStatus.BAD_REQUEST,
                        "Malformed or invalid request body",
                        request,
                        new LinkedHashMap<>()
                )
        );
    }

    // 400 - Missing required request parameter
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> handleMissingParameter(
            MissingServletRequestParameterException ex,
            HttpServletRequest request) {

        Map<String, String> errors = new LinkedHashMap<>();
        errors.put(ex.getParameterName(), "Required parameter is missing");

        return ResponseEntity.badRequest().body(
                createErrorResponse(
                        HttpStatus.BAD_REQUEST,
                        "Missing required parameter",
                        request,
                        errors
                )
        );
    }

    // 400 - Wrong parameter type
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(
            MethodArgumentTypeMismatchException ex,
            HttpServletRequest request) {

        Map<String, String> errors = new LinkedHashMap<>();
        errors.put(ex.getName(), "Invalid parameter value");

        return ResponseEntity.badRequest().body(
                createErrorResponse(
                        HttpStatus.BAD_REQUEST,
                        "Invalid parameter type",
                        request,
                        errors
                )
        );
    }

    // Preserve 405 - HTTP method not supported
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMethodNotSupported(
            HttpRequestMethodNotSupportedException ex,
            HttpServletRequest request) {

        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).body(
                createErrorResponse(
                        HttpStatus.METHOD_NOT_ALLOWED,
                        "HTTP method not supported",
                        request,
                        new LinkedHashMap<>()
                )
        );
    }

    // Preserve 415 - Unsupported media type
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleUnsupportedMediaType(
            HttpMediaTypeNotSupportedException ex,
            HttpServletRequest request) {

        return ResponseEntity.status(HttpStatus.UNSUPPORTED_MEDIA_TYPE).body(
                createErrorResponse(
                        HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                        "Unsupported media type",
                        request,
                        new LinkedHashMap<>()
                )
        );
    }

    // Preserve status codes from existing ResponseStatusException usage
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorResponse> handleResponseStatus(
            ResponseStatusException ex,
            HttpServletRequest request) {

        HttpStatusCode status = ex.getStatusCode();

        return ResponseEntity.status(status).body(
                createErrorResponse(
                        status,
                        ex.getReason() != null
                                ? ex.getReason()
                                : "Request failed",
                        request,
                        new LinkedHashMap<>()
                )
        );
    }

    // 500 - Unexpected server errors
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> catchAll(
            Exception ex,
            HttpServletRequest request) {

        logger.error("Unexpected error while processing request", ex);

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                createErrorResponse(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "Internal server error",
                        request,
                        new LinkedHashMap<>()
                )
        );
    }
}
