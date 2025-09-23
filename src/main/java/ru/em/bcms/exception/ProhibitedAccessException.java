package ru.em.bcms.exception;

public class ProhibitedAccessException extends RuntimeException{
    public ProhibitedAccessException(String s) {
        super(s);
    }
}
