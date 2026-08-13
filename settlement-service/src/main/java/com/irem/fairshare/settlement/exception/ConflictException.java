package com.irem.fairshare.settlement.exception;

/** Thrown when an active settlement already exists for the pair. Maps to HTTP 409. */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
