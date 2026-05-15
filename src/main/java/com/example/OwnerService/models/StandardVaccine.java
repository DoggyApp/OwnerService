package com.example.OwnerService.models;

public enum StandardVaccine {
    BORDETELLA("Bordetella",    1),
    RABIES("Rabies",            3);
    // Add new vaccines here:
    // DHPP("DHPP",             3),
    // LEPTOSPIROSIS("Leptospirosis", 1),

    public final String displayName;
    public final int expiresInYears;

    StandardVaccine(String displayName, int expiresInYears) {
        this.displayName = displayName;
        this.expiresInYears = expiresInYears;
    }
}