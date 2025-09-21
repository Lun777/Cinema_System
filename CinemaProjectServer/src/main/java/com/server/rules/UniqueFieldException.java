package com.server.rules;

public class UniqueFieldException extends RuntimeException {

    private final String fieldName;

    public UniqueFieldException(String fieldName, String message) {
        super(message);
        this.fieldName = fieldName;
    }

    public String getFieldName() {
        return fieldName;
    }
}
