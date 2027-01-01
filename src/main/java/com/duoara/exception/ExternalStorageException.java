package com.duoara.exception;

import org.springframework.http.HttpStatus;

public class ExternalStorageException extends ApiException {

    public ExternalStorageException(String message) {
        super(HttpStatus.BAD_GATEWAY, message);
    }
}
