package com.example.lawfirmverification.model;

import lombok.Data;

@Data
public class User {
    private final int userId;
    private final String name;
    private final String email;
    private final String role;

    public void viewRecords() {
        // UI-driven action in this prototype
    }

    public void startVerification() {
        // UI-driven action in this prototype
    }

    public void approveUpdate() {
        // UI-driven action in this prototype
    }

    public void flagForManualReview() {
        // UI-driven action in this prototype
    }

    public void receiveReport() {
        // Simulated by alert/status text in this prototype
    }
}
