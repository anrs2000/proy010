package es.cic.curso25.proy009.exceptiones;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(CreacionSecurityException.class)
    public ResponseEntity<String> handleCreacionSecurityException(CreacionSecurityException e){
        return ResponseEntity
        .status(HttpStatus.BAD_REQUEST)
        .body("Error: " + e.getMessage());
    }

    @ExceptionHandler(ModificacionSecurityException.class)
    public ResponseEntity<String> handleModificacionSecurityException(ModificacionSecurityException e){
        return ResponseEntity
        .status(HttpStatus.BAD_REQUEST)
        .body("Error: " + e.getMessage());
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<String> handleNotFoundException(NotFoundException e){
        return ResponseEntity
        .status(HttpStatus.NOT_FOUND)
        .body("Error: " + e.getMessage());
    }

}
