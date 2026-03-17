package com.example.lawfirmverification.service;

import com.example.lawfirmverification.model.Report;

import java.util.List;

public record ReportService(List<String> recipientList) {

    public String sendReport(Report report) {
        String reportBody = report.generateReport();
        return "Report sent to: " + String.join(", ", recipientList) + "\n\n" + reportBody;
    }
}
