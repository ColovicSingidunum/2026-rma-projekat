package com.selfstorage.rma.data.remote.dto;

/**
 * Podaci za registraciju koje klijent šalje API-ju da kreira novi korisnički nalog.
 */
public class RegisterRequest {
    public String email;
    public String password;
    public String ime;
    public String prezime;
    public String telefon;

    public RegisterRequest(String email, String password, String ime, String prezime, String telefon) {
        this.email = email;
        this.password = password;
        this.ime = ime;
        this.prezime = prezime;
        this.telefon = telefon;
    }
}
