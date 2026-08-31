package com.enelrith.execonomy.common;

import com.enelrith.execonomy.common.exception.AlreadyExistsException;
import com.enelrith.execonomy.common.exception.NotFoundException;
import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.time.DateTimeException;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {
    @ExceptionHandler(NotFoundException.class)
    ProblemDetail handleNotFoundException(NotFoundException e) {
        var problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
        problem.setTitle("Resource Not Found");
        problem.setProperty("code", "RESOURCE_NOT_FOUND");

        return problem;
    }

    @ExceptionHandler(AlreadyExistsException.class)
    ProblemDetail handleAlreadyExistsException(AlreadyExistsException e) {
        var problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
        problem.setTitle("Resource Already Exists");
        problem.setProperty("code", "RESOURCE_ALREADY_EXISTS");

        return problem;
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ProblemDetail handleDataIntegrityViolationException() {
        var problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT, "The request conflicts with existing data");
        problem.setTitle("Data Conflict");
        problem.setProperty("code", "DATA_CONFLICT");

        return problem;
    }

    @ExceptionHandler(ConstraintViolationException.class)
    ProblemDetail handleConstraintViolationException() {
        var problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Request validation failed");
        problem.setTitle("Invalid Request");
        problem.setProperty("code", "VALIDATION_FAILED");

        return problem;
    }

    @ExceptionHandler(DateTimeException.class)
    ProblemDetail handleDateTimeException() {
        var problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Invalid date or timezone");
        problem.setTitle("Invalid Request");
        problem.setProperty("code", "VALIDATION_FAILED");

        return problem;
    }
}
