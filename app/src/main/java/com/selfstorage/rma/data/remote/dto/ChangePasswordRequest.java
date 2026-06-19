package com.selfstorage.rma.data.remote.dto;

/**
 * Telo zahteva, podaci koje klijent šalje API-ju da promeni lozinku trenutnog korisnika.
 */
public class ChangePasswordRequest {
    public String oldPassword;
    public String newPassword;

    public ChangePasswordRequest(String oldPassword, String newPassword) {
        this.oldPassword = oldPassword;
        this.newPassword = newPassword;
    }
}
