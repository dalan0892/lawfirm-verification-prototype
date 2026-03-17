package com.example.lawfirmverification.service;

import com.example.lawfirmverification.model.LawFirmRecord;

import java.time.LocalDate;
import java.util.List;

public class DatabaseClient {

    public List<LawFirmRecord> getLawFirmRecords() {
        return List.of(
                new LawFirmRecord(1, "Anderson Legal Group", "New York", "Kings", "120 Main St, Brooklyn, NY", "718-555-1001", LocalDate.now().minusDays(7)),
                new LawFirmRecord(2, "Brighton Law Office", "New Jersey", "Hudson", "55 River Rd, Hoboken, NJ", "201-555-2202", LocalDate.now().minusDays(6)),
                new LawFirmRecord(3, "Carter & West", "California", "Orange", "88 Harbor Ave, Irvine, CA", "949-555-3303", LocalDate.now().minusDays(5))
        );
    }
}
