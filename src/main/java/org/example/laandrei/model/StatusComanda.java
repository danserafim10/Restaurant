package org.example.laandrei.model;

/**
 * Enum pentru statusul unei comenzi.
 */
public enum StatusComanda {
    IN_ASTEPTARE,   // Comandă nouă, în așteptare
    IN_PREPARARE,   // Bucătăria pregătește comanda
    LIVRATA,        // Comanda a fost livrată la masă
    PLATITA,        // Comanda a fost plătită
    ANULATA         // Comanda a fost anulată
}

