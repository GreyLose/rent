package ru.ssau.todo.exception;

public class NotFoundBookingException extends RuntimeException {
    public NotFoundBookingException() {
        super("Not found booking");
    }
}
