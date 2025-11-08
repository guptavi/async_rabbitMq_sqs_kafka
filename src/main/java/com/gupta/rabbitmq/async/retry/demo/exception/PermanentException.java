package com.gupta.rabbitmq.async.retry.demo.exception;

public class PermanentException extends RuntimeException {
    public PermanentException(String message) {
        super(message);
    }
}
