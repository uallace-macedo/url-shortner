package com.uallace.ziplink_core.modules.url.exceptions;

public class UrlNotFoundException extends RuntimeException {
    public UrlNotFoundException() {
        super("Url not found");
    }
}
