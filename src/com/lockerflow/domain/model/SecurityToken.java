package com.lockerflow.domain.model;

import java.util.UUID;

public class SecurityToken {
    private final String code;

    public SecurityToken() {
        // Genera un token aleatorio de 5 caracteres
        this.code = UUID.randomUUID().toString().substring(0, 5).toUpperCase();
    }

    public SecurityToken(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public boolean isValid(String inputCode) {
        return this.code.equals(inputCode);
    }
}
