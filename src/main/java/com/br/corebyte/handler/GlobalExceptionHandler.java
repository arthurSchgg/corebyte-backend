package com.br.corebyte.handler;

import com.br.corebyte.exception.cartException.CartItemNotFoundException;
import com.br.corebyte.exception.cartException.CartNotFoundException;
import com.br.corebyte.exception.cartException.EmptyCartException;
import com.br.corebyte.exception.cartException.InsufficientStockException;
import com.br.corebyte.exception.cartException.InvalidCartQuantityException;
import com.br.corebyte.exception.productException.ProductAlreadyExistsException;
import com.br.corebyte.exception.productException.ProductInUseException;
import com.br.corebyte.exception.productException.ProductNotFoundException;
import com.br.corebyte.exception.userException.InvalidCurrentPasswordException;
import com.br.corebyte.exception.userException.UserAlreadyExistsException;
import com.br.corebyte.exception.userException.UserNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;
import java.time.Instant;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(UserNotFoundException.class)
    public ProblemDetail handleUserNotFound(
            UserNotFoundException ex,
            HttpServletRequest request) {
        return createProblemDetail(
                HttpStatus.NOT_FOUND,
                "User not found",
                ex.getMessage(),
                request
        );
    }

    @ExceptionHandler(UserAlreadyExistsException.class)
    public ProblemDetail handleUserAlreadyExists(
            UserAlreadyExistsException ex,
            HttpServletRequest request) {
        return createProblemDetail(
                HttpStatus.CONFLICT,
                "User already exists",
                ex.getMessage(),
                request
        );
    }

    @ExceptionHandler(InvalidCurrentPasswordException.class)
    public ProblemDetail handleInvalidCurrentPassword(
            InvalidCurrentPasswordException ex,
            HttpServletRequest request) {
        return createProblemDetail(
                HttpStatus.BAD_REQUEST,
                "Invalid current password",
                ex.getMessage(),
                request
        );
    }

    @ExceptionHandler(ProductNotFoundException.class)
    public ProblemDetail handleProductNotFound(
            ProductNotFoundException ex,
            HttpServletRequest request) {
        return createProblemDetail(
                HttpStatus.NOT_FOUND,
                "Product not found",
                ex.getMessage(),
                request
        );
    }

    @ExceptionHandler(ProductAlreadyExistsException.class)
    public ProblemDetail handleProductAlreadyExists(
            ProductAlreadyExistsException ex,
            HttpServletRequest request) {
        return createProblemDetail(
                HttpStatus.CONFLICT,
                "Product already exists",
                ex.getMessage(),
                request
        );
    }

    @ExceptionHandler(ProductInUseException.class)
    public ProblemDetail handleProductInUse(
            ProductInUseException ex,
            HttpServletRequest request) {
        return createProblemDetail(
                HttpStatus.CONFLICT,
                "Product in use",
                ex.getMessage(),
                request
        );
    }

    @ExceptionHandler(InvalidCartQuantityException.class)
    public ProblemDetail handleInvalidCartQuantity(
            InvalidCartQuantityException ex,
            HttpServletRequest request) {
        return createProblemDetail(
                HttpStatus.BAD_REQUEST,
                "Invalid cart quantity",
                ex.getMessage(),
                request
        );
    }

    @ExceptionHandler(CartNotFoundException.class)
    public ProblemDetail handleCartNotFound(
            CartNotFoundException ex,
            HttpServletRequest request) {
        return createProblemDetail(
                HttpStatus.NOT_FOUND,
                "Cart not found",
                ex.getMessage(),
                request
        );
    }

    @ExceptionHandler(CartItemNotFoundException.class)
    public ProblemDetail handleCartItemNotFound(
            CartItemNotFoundException ex,
            HttpServletRequest request) {
        return createProblemDetail(
                HttpStatus.NOT_FOUND,
                "Cart item not found",
                ex.getMessage(),
                request
        );
    }

    @ExceptionHandler(InsufficientStockException.class)
    public ProblemDetail handleInsufficientStock(
            InsufficientStockException ex,
            HttpServletRequest request) {
        return createProblemDetail(
                HttpStatus.CONFLICT,
                "Insufficient stock",
                ex.getMessage(),
                request
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {

        ProblemDetail problem = createProblemDetail(
                HttpStatus.BAD_REQUEST,
                "Validation failed",
                "One or more fields contain invalid values",
                request
        );

        problem.setProperty(
                "errors",
                ex.getBindingResult()
                        .getFieldErrors()
                        .stream()
                        .map(error -> error.getField() + ": " + error.getDefaultMessage())
                        .toList()
        );

        return problem;
    }

    private ProblemDetail createProblemDetail(
            HttpStatus status,
            String title,
            String detail,
            HttpServletRequest request) {

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                status,
                detail
        );

        problem.setTitle(title);
        problem.setType(URI.create("about:blank"));
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("timestamp", Instant.now());

        return problem;
    }

    @ExceptionHandler(EmptyCartException.class)
    public ProblemDetail handleEmptyCart(
            EmptyCartException ex,
            HttpServletRequest request) {

        return createProblemDetail(
                HttpStatus.CONFLICT,
                "Empty cart",
                ex.getMessage(),
                request
        );
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ProblemDetail handleBadCredentials(
            BadCredentialsException ex,
            HttpServletRequest request) {

        return createProblemDetail(
                HttpStatus.UNAUTHORIZED,
                "Authentication failed",
                "Invalid email or password",
                request
        );
    }
}