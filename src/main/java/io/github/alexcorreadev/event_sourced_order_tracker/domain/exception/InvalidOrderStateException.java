package io.github.alexcorreadev.event_sourced_order_tracker.domain.exception;

public class InvalidOrderStateException extends RuntimeException {
    public InvalidOrderStateException(String message) {
        super(message);
    }
}