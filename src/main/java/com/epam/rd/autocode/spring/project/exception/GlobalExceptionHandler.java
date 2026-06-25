package com.epam.rd.autocode.spring.project.exception;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.ui.Model;
import org.springframework.validation.BindException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.util.Locale;
import java.util.stream.Collectors;

@ControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private final MessageSource messageSource;

    @ExceptionHandler(NotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleNotFoundException(NotFoundException ex, Model model, Locale locale) {
        logger.warn("Resource not found: {}", ex.getMessage());
        model.addAttribute("errorTitle", messageSource.getMessage(
                "common.error.title.notFound", null,
                "Resource Not Found", locale));
        model.addAttribute("errorMessage", ex.getMessage());
        return "error/error_page";
    }

    @ExceptionHandler(NoHandlerFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleNoHandlerFoundException(NoHandlerFoundException ex, Model model, Locale locale) {
        logger.warn("Static resource or page not found: {}", ex.getRequestURL());

        model.addAttribute("errorTitle", messageSource.getMessage(
                "common.error.title.noHandlerFound", null,
                "Page Not Found", locale));
        model.addAttribute("errorMessage",  messageSource.getMessage(
                "common.error.msg.noHandlerFound", null,
                "The requested resource or page was not found.", locale));
        return "error/error_page";
    }

    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String handleAccessDeniedException(AccessDeniedException ex, Model model, Locale locale) {
        logger.warn("Access denied: {}", ex.getMessage());
        model.addAttribute("errorTitle", messageSource.getMessage(
                "common.error.title.accessDenied", null,
                "Access Denied", locale));
        model.addAttribute("errorMessage", messageSource.getMessage(
                "common.error.msg.accessDenied", null,
                "Sorry! You don't have permission to do this.", locale));
        return "error/error_page";
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    @ResponseStatus(HttpStatus.METHOD_NOT_ALLOWED)
    public String handleHttpRequestMethodNotSupportedException(HttpRequestMethodNotSupportedException ex, Model model, Locale locale) {
        logger.warn("HTTP method not supported: {}", ex.getMessage());
        model.addAttribute("errorTitle",  messageSource.getMessage(
                "common.error.title.methodNotAllowed", null,
                "Method Not Allowed", locale));
        model.addAttribute("errorMessage", messageSource.getMessage(
                "common.error.msg.methodNotAllowed", null,
                "This request is not supported.", locale));
        return "error/error_page";
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, BindException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleMethodArgumentNotValidException(Exception ex, Model model, Locale locale) {
        BindingResult bindingResult = (ex instanceof MethodArgumentNotValidException)
                ? ((MethodArgumentNotValidException) ex).getBindingResult()
                : ((BindException) ex).getBindingResult();

        String errorMessage = bindingResult.getFieldErrors()
                .stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));

        logger.warn("Data validation failed: {}", errorMessage);
        model.addAttribute("errorTitle", messageSource.getMessage(
                "common.error.title.validation", null,
                "Validation Error", locale));
        model.addAttribute("errorMessage", errorMessage);
        return "error/error_page";
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleGlobalException(Exception ex, Model model, Locale locale) {
        logger.error("An unexpected error occurred: ", ex);
        model.addAttribute("errorTitle", messageSource.getMessage(
                "common.error.title.internal", null,
                "Internal Server Error", locale));
        model.addAttribute("errorMessage", messageSource.getMessage(
                "common.error.msg.internal", null,
                "Oops! Something went wrong while processing your request. Please try again later.", locale));
        return "error/error_page";
    }
}
