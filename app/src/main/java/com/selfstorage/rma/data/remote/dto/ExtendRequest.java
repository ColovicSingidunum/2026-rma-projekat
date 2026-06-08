package com.selfstorage.rma.data.remote.dto;

/**
 * Telo zahteva, podaci koje klijent šalje API-ju da produži zakup za određeni broj meseci.
 */
public class ExtendRequest {
    public int dodatniMeseci;

    public ExtendRequest(int dodatniMeseci) {
        this.dodatniMeseci = dodatniMeseci;
    }
}
