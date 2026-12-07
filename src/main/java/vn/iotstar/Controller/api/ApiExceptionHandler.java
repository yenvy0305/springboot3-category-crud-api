package vn.iotstar.Controller.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import vn.iotstar.Exception.StorageException;
import vn.iotstar.model.Response;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(StorageException.class)
    public ResponseEntity<Response> handleStorageException(StorageException exception) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new Response(false, exception.getMessage(), null));
    }
}
