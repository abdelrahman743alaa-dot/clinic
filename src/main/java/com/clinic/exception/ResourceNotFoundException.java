package com.clinic.exception;

public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String resource, Long id) {
        super("no " + resource + " with id " + id);
    }
}
