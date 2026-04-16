package ru.ssau.todo.exception;

public class IncorrectDataException extends RuntimeException {
    public IncorrectDataException() {
        super("Некорректные даты");
    }
}
