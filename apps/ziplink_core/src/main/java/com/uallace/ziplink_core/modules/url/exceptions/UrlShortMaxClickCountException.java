package com.uallace.ziplink_core.modules.url.exceptions;

public class UrlShortMaxClickCountException extends RuntimeException {
    public UrlShortMaxClickCountException() {
        super("Please provide a max_click_count value bigger than actual clicks count");
    }
}
