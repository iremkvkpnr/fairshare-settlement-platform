package com.irem.fairshare.notification.exception;

/** Thrown when a notification does not exist. Maps to HTTP 404. */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
