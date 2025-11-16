package com.parts.management.error.exceptions;

import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;

import com.parts.management.error.ExceptionsList;

public class ConflictException extends ExceptionsList {

    // private static final Logger l =
    // LoggerFactory.getLogger(ConflictExceptions.class);

    public ConflictException(String message) {

        super(message);
        // l.info("ConflictExceptions class");

    }

    @Override
    public HttpStatus getStatus() {
        return HttpStatus.CONFLICT;
    }
}
