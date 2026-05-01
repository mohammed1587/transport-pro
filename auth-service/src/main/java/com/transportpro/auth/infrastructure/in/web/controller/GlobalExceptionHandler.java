package com.transportpro.auth.infrastructure.in.web.controller;

import com.transportpro.auth.application.dto.ApiErrorDTO;
import com.transportpro.auth.domain.exception.*;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ApiErrorDTO> handleNotFound(UserNotFoundException e, HttpServletRequest req) {
        return build(HttpStatus.NOT_FOUND, e.getErrorCode(), e.getMessage(), req);
    }

    @ExceptionHandler(UserBlockedException.class)
    public ResponseEntity<ApiErrorDTO> handleBlocked(UserBlockedException e, HttpServletRequest req) {
        return build(HttpStatus.LOCKED, e.getErrorCode(), e.getMessage(), req);
    }

    @ExceptionHandler(UserDeletedException.class)
    public ResponseEntity<ApiErrorDTO> handleDeleted(UserDeletedException e, HttpServletRequest req) {
        return build(HttpStatus.GONE, e.getErrorCode(), e.getMessage(), req);
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<ApiErrorDTO> handleInvalidCreds(InvalidCredentialsException e, HttpServletRequest req) {
        return build(HttpStatus.UNAUTHORIZED, e.getErrorCode(), e.getMessage(), req);
    }

    @ExceptionHandler(EmailAlreadyExistsException.class)
    public ResponseEntity<ApiErrorDTO> handleEmailExists(EmailAlreadyExistsException e, HttpServletRequest req) {
        return build(HttpStatus.CONFLICT, e.getErrorCode(), e.getMessage(), req);
    }

    @ExceptionHandler({WeakPasswordException.class, InvalidEmailException.class})
    public ResponseEntity<ApiErrorDTO> handleValidation(DomainException e, HttpServletRequest req) {
        return build(HttpStatus.BAD_REQUEST, e.getErrorCode(), e.getMessage(), req);
    }

    @ExceptionHandler(TokenExpiredException.class)
    public ResponseEntity<ApiErrorDTO> handleTokenExpired(TokenExpiredException e, HttpServletRequest req) {
        return build(HttpStatus.UNAUTHORIZED, e.getErrorCode(), e.getMessage(), req);
    }

    @ExceptionHandler(InvalidTokenException.class)
    public ResponseEntity<ApiErrorDTO> handleInvalidToken(InvalidTokenException e, HttpServletRequest req) {
        return build(HttpStatus.UNAUTHORIZED, e.getErrorCode(), e.getMessage(), req);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiErrorDTO> handleAccessDenied(AccessDeniedException e, HttpServletRequest req) {
        return build(HttpStatus.FORBIDDEN, "AUTH_403", "Accès refusé", req);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorDTO> handleBeanValidation(MethodArgumentNotValidException e, HttpServletRequest req) {
        var message = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));
        return build(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", message, req);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorDTO> handleGeneric(Exception e, HttpServletRequest req) {
        log.error("Erreur inattendue", e);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", "Erreur interne", req);
    }

    private ResponseEntity<ApiErrorDTO> build(HttpStatus status, String code, String msg, HttpServletRequest req) {
        return ResponseEntity.status(status)
                .body(ApiErrorDTO.of(code, msg, status.value(), req.getRequestURI()));
    }
}
