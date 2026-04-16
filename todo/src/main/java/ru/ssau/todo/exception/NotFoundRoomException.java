package ru.ssau.todo.exception;

public class NotFoundRoomException extends RuntimeException {
    public NotFoundRoomException() {
        super("Not found room");
    }
}
