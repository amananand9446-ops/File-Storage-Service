package com.assignment.filestorageservice.exception;

public class FileNotFoundInStorageException extends RuntimeException {

    public FileNotFoundInStorageException(String message) {
        super(message);
    }
}