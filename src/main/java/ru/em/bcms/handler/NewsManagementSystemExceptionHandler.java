package ru.em.bcms.handler;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import ru.em.bcms.exception.AccessDeniedException;
import ru.em.bcms.exception.DecryptionCardException;
import ru.em.bcms.exception.EncryptionCardException;
import ru.em.bcms.exception.EntityNotFoundException;
import ru.em.bcms.exception.NoAuthorizationException;
import ru.em.bcms.exception.ProhibitedAccessException;


@Slf4j
@RestControllerAdvice
public class NewsManagementSystemExceptionHandler {

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<IncorrectData> handleAccessDenied(AccessDeniedException exception) {
        log.info("Access denied");
        return getResponse("AccessDeniedException", exception.getMessage(), HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(DecryptionCardException.class)
    public ResponseEntity<IncorrectData> handleDecryptionError(DecryptionCardException exception) {
        log.info("Card decryption failed");
        return getResponse("DecryptionCardException", exception.getMessage(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(EncryptionCardException.class)
    public ResponseEntity<IncorrectData> handleEncryptionError(EncryptionCardException exception) {
        log.info("Card encryption failed");
        return getResponse("EncryptionCardException", exception.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<IncorrectData> handleEntityNotFound(EntityNotFoundException exception) {
        log.info("Entity not found");
        return getResponse("EntityNotFoundException", exception.getMessage(), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(NoAuthorizationException.class)
    public ResponseEntity<IncorrectData> handleNoAuthorization(NoAuthorizationException exception) {
        log.info("No authorization");
        return getResponse("NoAuthorizationException", exception.getMessage(), HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(ProhibitedAccessException.class)
    public ResponseEntity<IncorrectData> handleProhibitedAccess(ProhibitedAccessException exception) {
        log.info("Prohibited access");
        return getResponse("ProhibitedAccessException", exception.getMessage(), HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<IncorrectData> handleRuntime(RuntimeException exception) {
        log.info("Unhandled runtime exception");
        return getResponse("RuntimeException", "Server error", HttpStatus.INTERNAL_SERVER_ERROR);
    }

    private static ResponseEntity<IncorrectData> getResponse(String name, String message, HttpStatus status) {
        IncorrectData incorrectData = new IncorrectData(name, message, status.toString());
        log.info("Returning status: {}, response: {}", status, incorrectData);
        return ResponseEntity.status(status).body(incorrectData);
    }
}

