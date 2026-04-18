package com.motormasters.MotorMastersAI.config;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class ValidationExceptionHandler {

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<?> handleValidation(MethodArgumentNotValidException ex) {
    var errors = ex.getBindingResult().getFieldErrors()
        .stream()
        .map(fe -> fe.getDefaultMessage())
        .collect(Collectors.toList());

    Map<String, Object> body = new HashMap<>();
    body.put("errors", errors);
    body.put("message", String.join(", ", errors));

    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
  }
}
