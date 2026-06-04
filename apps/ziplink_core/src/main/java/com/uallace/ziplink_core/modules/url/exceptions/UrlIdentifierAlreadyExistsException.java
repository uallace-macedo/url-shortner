package com.uallace.ziplink_core.modules.url.exceptions;

public class UrlIdentifierAlreadyExistsException extends RuntimeException {
    public UrlIdentifierAlreadyExistsException() {
        super("This identifier already exists");
    }
}
