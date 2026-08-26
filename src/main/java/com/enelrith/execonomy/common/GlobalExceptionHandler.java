package com.enelrith.execonomy.common;

import com.enelrith.execonomy.common.exception.AlreadyExistsException;
import com.enelrith.execonomy.common.exception.FailedToReadFileException;
import com.enelrith.execonomy.common.exception.InvalidFileContentException;
import com.enelrith.execonomy.common.exception.NotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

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

    @ExceptionHandler(FailedToReadFileException.class)
    ProblemDetail handleFailedToReadFileException(FailedToReadFileException e) {
        var problem = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        problem.setTitle("Failed To Read File");
        problem.setProperty("code", "FAILED_TO_READ_FILE");

        return problem;
    }

    @ExceptionHandler(InvalidFileContentException.class)
    ProblemDetail handleInvalidFileContentException(InvalidFileContentException e) {
        var problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
        problem.setTitle("Invalid File Content");
        problem.setProperty("code", "INVALID_FILE_CONTENT");

        return problem;
    }
}
