package com.university.rmi;

public interface SecurityTokenValidator {
    boolean isValid(String token);
}