package com.uallace.ziplink_core.modules.auth.exceptions;

public class UsersEmailAlreadyRegisteredException extends RuntimeException {
    public UsersEmailAlreadyRegisteredException(String email) {
        super("'" + email + "' email is already registered");
    }
}
