package com.ai.domain;

import java.util.Arrays;

/**
 * Canal por el que se realiza la solicitud de emisión de tarjeta.
 */
public enum Channel {

    MOBILE_APP,
    WEB,
    BRANCH,
    ATM;

    public static Channel from(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return Arrays.stream(values())
                .filter(c -> c.name().equalsIgnoreCase(value.trim()))
                .findFirst()
                .orElse(null);
    }

    public static boolean isValid(String value) {
        return from(value) != null;
    }
}
