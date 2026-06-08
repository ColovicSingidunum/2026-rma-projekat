package com.selfstorage.rma.data.remote.dto;

/**
 * Telo greške koje API vraća kada zahtev ne uspe.
 */
public class ApiError {
    public String timestamp;
    public int status;
    public String error;
    public String message;
}
