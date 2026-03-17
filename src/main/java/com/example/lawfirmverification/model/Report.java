package com.example.lawfirmverification.model;

import lombok.Data;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Data
public class Report {
    private final int reportId;
    private final LocalDate createdDate;
    private int totalRecords;
    private String reportStatus;
    private final List<VerificationResult> results = new ArrayList<>();

    public void addResult(VerificationResult result) {
        results.add(result);
        totalRecords = results.size();
    }

    public String generateReport() {
        this.reportStatus = "GENERATED";

        long unchangedCount = results.stream().filter(r -> "UNCHANGED".equals(r.getResultType())).count();
        long updateCount = results.stream().filter(r -> "UPDATE_NEEDED".equals(r.getResultType())).count();
        long reviewCount = results.stream().filter(r -> "MANUAL_REVIEW".equals(r.getResultType())).count();

        StringBuilder builder = new StringBuilder();
        builder.append("Report ID: ").append(reportId).append("\n")
                .append("Created: ").append(createdDate).append("\n")
                .append("Total results: ").append(totalRecords).append("\n")
                .append("Unchanged: ").append(unchangedCount).append("\n")
                .append("Update needed: ").append(updateCount).append("\n")
                .append("Manual review: ").append(reviewCount).append("\n")
                .append("Status: ").append(reportStatus).append("\n\n");

        for (VerificationResult result : results) {
            builder.append("Result ID: ").append(result.getResultId()).append("\n")
                    .append("Type: ").append(result.getResultType()).append("\n")
                    .append("Action: ").append(result.getActionStatus()).append("\n")
                    .append("Summary: ").append(result.getSummary()).append("\n")
                    .append("Date: ").append(result.getVerificationDate()).append("\n\n");
        }

        return builder.toString();
    }

    public List<VerificationResult> getResults() {
        return Collections.unmodifiableList(results);
    }
}