package com.selfstorage.rma.data.remote.dto;

/**
 * Telo zahteva, podaci koje klijent šalje API-ju da ažurira podatke profila trenutnog korisnika.
 */
public class UpdateProfileRequest {
    public String ime;
    public String prezime;
    public String telefon;

    public UpdateProfileRequest(String ime, String prezime, String telefon) {
        this.ime = ime;
        this.prezime = prezime;
        this.telefon = telefon;
    }
}
