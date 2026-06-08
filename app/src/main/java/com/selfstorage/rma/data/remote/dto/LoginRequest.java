package com.selfstorage.rma.data.remote.dto;

/**
 * Podaci za prijavu koje klijent šalje API-ju da autentifikuje korisnika.
 */
public class LoginRequest {
    public String email;
    public String password;

    public LoginRequest(String email, String password) {
        this.email = email;
        this.password = password;
    }
}
