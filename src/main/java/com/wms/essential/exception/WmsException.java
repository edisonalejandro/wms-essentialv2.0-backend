package com.wms.essential.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class WmsException extends RuntimeException {

    private final String errorCode;
    private final HttpStatus status;

    public WmsException(String errorCode, String message, HttpStatus status) {
        super(message);
        this.errorCode = errorCode;
        this.status = status;
    }

    public static WmsException notFound(String resource, String id) {
        return new WmsException("NOT_FOUND",
                resource + " con código '" + id + "' no encontrado", HttpStatus.NOT_FOUND);
    }

    public static WmsException conflict(String message) {
        return new WmsException("CONFLICT", message, HttpStatus.CONFLICT);
    }

    public static WmsException unprocessable(String message, String campo) {
        return new WmsException("UNPROCESSABLE", message, HttpStatus.UNPROCESSABLE_ENTITY);
    }

    public static WmsException forbidden(String message) {
        return new WmsException("FORBIDDEN", message, HttpStatus.FORBIDDEN);
    }
}
