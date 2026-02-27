package com.employee.EmpDTO.Exceptions;

public class FileIsEmptyException extends RuntimeException {

    public FileIsEmptyException(String message) {
        super(message);
    }
}