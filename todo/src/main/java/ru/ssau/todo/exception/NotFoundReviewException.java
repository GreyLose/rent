package ru.ssau.todo.exception;

public class NotFoundReviewException extends RuntimeException {
    public NotFoundReviewException() {
        super("Not found review");
    }
}
