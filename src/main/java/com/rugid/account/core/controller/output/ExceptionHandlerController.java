package com.rugid.account.core.controller.output;

import com.rugid.account.dto.input.ErrorInformationResponse;
import com.rugid.account.exception.EntityNotFoundException;
import com.rugid.account.exception.EntitySimilarDataException;
import com.rugid.account.exception.RegistrationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.Nullable;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Arrays;

@RestControllerAdvice
@Slf4j
public class ExceptionHandlerController {

    public ExceptionHandlerController(@Value("${spring.profiles.active}") String[] profiles) {
        this.profiles = profiles;
    }

    private final String[] profiles;
    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class, IllegalCallerException.class})
    public ResponseEntity<?> onInvalidArgumentException(RuntimeException e) {
        return this.handle(e, HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<?> onEntityNotFoundException(RuntimeException e){
        return  this.handle(e, HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(RegistrationException.class)
    public String registrationException(RegistrationException ex) {
        return ex.getMessage();
    }

    @ExceptionHandler(EntitySimilarDataException.class)
    public String EntitySimilarDataException(EntitySimilarDataException e){
        return  e.getMessage();
    }

    private ResponseEntity<?> handle(Throwable e, HttpStatus status, @Nullable String message) {
        log.error("Controller-handled error: ", e);
        if (Arrays.asList(profiles).contains("windows") || Arrays.asList(profiles).contains("linuxdev")) {
            return ResponseEntity.status(status).body(new ErrorInformationResponse(e.getMessage()));
        }
        return ResponseEntity.status(status).body(new ErrorInformationResponse(message));
    }
}
