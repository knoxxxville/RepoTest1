package com.ai.exception;

import java.util.UUID;

public class AlreadyHasActiveDebitCardException extends RuntimeException {

    public AlreadyHasActiveDebitCardException(UUID customerId) {
        super("Customer already has active debit card: " + customerId);
    }
}
