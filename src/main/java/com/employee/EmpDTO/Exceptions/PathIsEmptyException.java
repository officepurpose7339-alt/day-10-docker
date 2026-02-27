package com.employee.EmpDTO.Exceptions;

public class PathIsEmptyException extends RuntimeException {
    public PathIsEmptyException(String message) {
        super(message);
    }
}
