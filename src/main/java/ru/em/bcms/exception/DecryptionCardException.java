package ru.em.bcms.exception;

public class DecryptionCardException extends RuntimeException {
    public DecryptionCardException(String message) {
        super(message);
    }
    public DecryptionCardException(String message, Throwable cause) {}
}
