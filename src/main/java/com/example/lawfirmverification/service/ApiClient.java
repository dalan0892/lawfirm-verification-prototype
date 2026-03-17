package com.example.lawfirmverification.service;

import com.example.lawfirmverification.model.LawFirmRecord;

public class ApiClient {

    public String fetchExternalData(LawFirmRecord record) {
        return switch (record.recordId()) {
            case 1 -> record.address() + " | " + record.phoneNumber();
            case 2 -> "77 River Rd, Hoboken, NJ | 201-555-2222";
            default -> "INCOMPLETE";
        };
    }
}
