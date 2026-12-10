package com.eda.springsrc.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import lombok.extern.slf4j.Slf4j;

import java.net.URI;

import static net.logstash.logback.argument.StructuredArguments.kv;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleGlobalException(Exception ex, WebRequest request) {
        log.error("Unexpected error occurred: {}, {}", kv("error", ex.getMessage()), ex);

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "An unexpected error occurred."
        );
        // TODO: Replace with actual documentation URL (e.g., https://docs.yourcompany.com/api/errors/internal-server-error)
        problem.setType(URI.create("https://api.example.com/errors/internal-server-error"));
        problem.setTitle("Internal Server Error");

        return problem;
    }

}
