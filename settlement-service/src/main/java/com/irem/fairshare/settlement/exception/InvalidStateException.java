package com.irem.fairshare.settlement.exception;

/** Thrown on an illegal state-machine transition (e.g. confirming a REJECTED settlement). Maps to HTTP 409. */
public class InvalidStateException extends RuntimeException {

    public InvalidStateException(String message) {
        super(message);
    }
}
