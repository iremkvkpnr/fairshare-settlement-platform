package com.irem.fairshare.expense.exception;

/** Thrown when business validation fails (bad split totals, non-member payer, ...). Maps to HTTP 400. */
public class ValidationException extends RuntimeException {

    public ValidationException(String message) {
        super(message);
    }
}
