package ru.mephi.orm.service;

public class DomainException extends RuntimeException {
    public enum Kind { NOT_FOUND, FORBIDDEN, CONFLICT }
    private final Kind kind;
    public DomainException(Kind kind, String message) { super(message); this.kind = kind; }
    public Kind getKind() { return kind; }
}

