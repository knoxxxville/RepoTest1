package com.ai.exception;

public class InvalidChannelException extends RuntimeException {

    public InvalidChannelException(String channel) {
        super("Invalid channel: " + channel);
    }
}
