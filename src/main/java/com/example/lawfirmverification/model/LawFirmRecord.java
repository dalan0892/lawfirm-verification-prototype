package com.example.lawfirmverification.model;

import java.time.LocalDate;

public record LawFirmRecord(int recordId,
                            String firmName,
                            String state,
                            String county,
                            String address,
                            String phoneNumber,
                            LocalDate lastVerifiedDate) {

    public String displayRecord() {
        return firmName + " | " + state + " | " + county + " | " + address + " | " + phoneNumber;
    }

    public LawFirmRecord updateRecord(String newAddress, String newPhoneNumber) {
        return new LawFirmRecord(recordId, firmName, state, county, newAddress, newPhoneNumber, LocalDate.now());
    }
}
