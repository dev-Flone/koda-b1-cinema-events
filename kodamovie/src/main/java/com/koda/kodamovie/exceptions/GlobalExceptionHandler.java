package com.koda.kodamovie.exceptions;

import java.net.URI;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import com.koda.kodamovie.movie.exceptions.InvalidMovieRequestException;
import com.koda.kodamovie.ticket.exceptions.ResourceNotFoundException;

import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Attachment Exception
    @ExceptionHandler(AttachmentException.class)
    public ProblemDetail handleAttachmentException(AttachmentException ex, HttpServletRequest request) {

        ProblemDetail problem = ProblemDetail.forStatus(ex.getStatus());

        problem.setTitle("Attachment Error");
        problem.setDetail(ex.getMessage());
        problem.setInstance(URI.create(request.getRequestURI()));

        return problem;
    }

    // Max Upload Size
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ProblemDetail handleMaxUploadSizeExceeded(MaxUploadSizeExceededException ex, HttpServletRequest request) {

        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.CONTENT_TOO_LARGE);

        problem.setTitle("File Too Large");
        problem.setDetail("Uploaded file exceeds the maximum allowed size.");
        problem.setInstance(URI.create(request.getRequestURI()));

        return problem;

    }

    // Illegal Argument Exception
    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail handleIllegalArgument(IllegalArgumentException ex, HttpServletRequest request) {

        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);

        problem.setTitle("Invalid Request");
        problem.setDetail(ex.getMessage());
        problem.setInstance(URI.create(request.getRequestURI()));

        return problem;
    }

    // Not Found
    @ExceptionHandler(ResourceNotFoundException.class)
    public ProblemDetail handleTicketNotFound(ResourceNotFoundException ex, HttpServletRequest request) {

        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.NOT_FOUND);

        problem.setTitle("Resource Not Found");
        problem.setDetail(ex.getMessage());
        problem.setInstance(URI.create(request.getRequestURI()));

        return problem;
    }

    // Bad Request
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleBadRequest(MethodArgumentNotValidException ex, HttpServletRequest request) {

        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);

        Map<String, String> errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .collect(Collectors.toMap(
                        error -> error.getField(),
                        error -> error.getDefaultMessage(),
                        (existing, replacement) -> existing));

        problem.setTitle("Validation Error");
        problem.setDetail("One or more fields contain invalid values.");
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("errors", errors);

        return problem;
    }

    // Business Rule Violation
    @ExceptionHandler(TicketRuleViolationException.class)
    public ProblemDetail handleTicketRuleViolation(
            TicketRuleViolationException ex,
            HttpServletRequest request) {

        ProblemDetail problem = ProblemDetail.forStatus(
                HttpStatus.UNPROCESSABLE_ENTITY);

        problem.setTitle("Business Rule Violation");
        problem.setDetail(ex.getMessage());
        problem.setInstance(URI.create(request.getRequestURI()));

        return problem;

    }

    // Invalid Movie
    @ExceptionHandler(InvalidMovieRequestException.class)
    public ProblemDetail handleInvalidMovieRequest(InvalidMovieRequestException ex, HttpServletRequest request) {

        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);

        problem.setTitle("Invalid Movie Request");
        problem.setDetail(ex.getMessage());
        problem.setInstance(URI.create(request.getRequestURI()));

        return problem;
    }

    @ExceptionHandler(DuplicateSeatException.class)
    public ProblemDetail handleDuplicateSeat(DuplicateSeatException ex, HttpServletRequest request) {

        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.CONFLICT);

        problem.setTitle("Duplicate Seat");
        problem.setDetail(ex.getMessage());
        problem.setInstance(URI.create(request.getRequestURI()));

        return problem;
    }
}