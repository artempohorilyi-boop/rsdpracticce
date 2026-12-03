package com.ua.amazonua.exception;

public class DisciplineNotFoundException extends RuntimeException {
    public DisciplineNotFoundException(Long id) { super("Дисципліну з id=" + id + " не знайдено"); }
}
