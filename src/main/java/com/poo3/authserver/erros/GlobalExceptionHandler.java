package com.poo3.authserver.erros;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResponse> formatarMethodArgumentNotValid(
        MethodArgumentNotValidException ex, HttpServletRequest request
    ) {
        var detalhes = ex.getBindingResult().getFieldErrors()
            .stream()
            .collect(Collectors.toMap(
                FieldError::getField,
                FieldError::getDefaultMessage,
                (mensagemExistente, novaMensagem) -> mensagemExistente + ", " + novaMensagem
            ));
        return ResponseEntity
            .status(HttpStatus.UNPROCESSABLE_CONTENT)
            .body(new ErroResponse(request,
                "Corpo da requisição inválido.", detalhes)
            );
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErroResponse> formatarConstraintViolation(
        ConstraintViolationException ex, HttpServletRequest request
    ) {
        var detalhes = ex.getConstraintViolations()
            .stream().collect(Collectors.toMap(
                erro -> {
                    var path = erro.getPropertyPath().toString();
                    return path.substring(path.lastIndexOf('.') + 1);
                },
                ConstraintViolation::getMessage
            ));
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(new ErroResponse(request,
                    "Requisição inválida", detalhes
                )
            );
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroResponse> formatarHttpMessageNotReadable(
        HttpMessageNotReadableException ex, HttpServletRequest request
    ) {
        var detalhes = Map.of("causa", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(new ErroResponse(request,
                    "JSON da requisição inválido", detalhes
                )
            );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroResponse> formatarException(
        Exception ex, HttpServletRequest request
    ) {
        var responseStatus = AnnotatedElementUtils.findMergedAnnotation(
            ex.getClass(), ResponseStatus.class
        );
        if (responseStatus == null) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErroResponse(request, "Erro inesperado no servidor."));
        }
        var mensagem = ex.getMessage() != null ?
            ex.getMessage() :
            responseStatus.value().getReasonPhrase();
        return ResponseEntity.status(responseStatus.value())
            .body(new ErroResponse(request, mensagem));
    }
}