package com.parts.management.error;

import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;

public abstract class ExceptionsList extends RuntimeException {
    // private static final Logger logger =
    // LoggerFactory.getLogger(ApiListExceptions.class);

    public ExceptionsList(String message) {
        super(message);
        // logger.info("ApiListExceptions class");
    }

    public abstract HttpStatus getStatus();

}
