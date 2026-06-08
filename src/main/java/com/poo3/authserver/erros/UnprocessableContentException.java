package com.poo3.authserver.erros;

public class UnprocessableContentException extends BadRequestException {
    public UnprocessableContentException(String message) {
        super(message);
    }

    public UnprocessableContentException(String message, Throwable cause) {
        super(message, cause);
    }
}
