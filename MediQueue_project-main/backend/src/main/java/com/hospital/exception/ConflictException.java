package com.hospital.exception;

/** Thrown when a booking loses a concurrency race (slot taken / optimistic lock failure). */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
