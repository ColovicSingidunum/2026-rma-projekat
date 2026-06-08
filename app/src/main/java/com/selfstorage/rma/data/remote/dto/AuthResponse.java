package com.selfstorage.rma.data.remote.dto;

/**
 * Rezultat autentikacije koji API vraća nakon prijave ili registracije.
 */
public class AuthResponse {
    public String token;
    public String email;
    public String role;
}
