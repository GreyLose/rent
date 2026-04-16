package ru.ssau.todo.exception;

public class LittleTimeException extends RuntimeException {
    public LittleTimeException() {
        super("Минимум 1 час");
    }
}
