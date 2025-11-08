package com.gupta.rabbitmq.async.retry.demo.exception;

public class TransientException extends RuntimeException {
    public TransientException(String message) {
        super(message);
    }
}
