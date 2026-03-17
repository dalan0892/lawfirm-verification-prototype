package com.example.lawfirmverification.model;

import lombok.Data;

import java.time.LocalDate;
import java.util.Objects;

@Data
public class VerificationResult {
    private final int resultId;
    private String resultType;
    private String summary;
    private final LocalDate verificationDate;

    private String apiData;
    private String websiteData;
    private String screenshotPath;
    private String actionStatus;

    public VerificationResult(int resultId) {
        this.resultId = resultId;
        this.verificationDate = LocalDate.now();
        this.actionStatus = "NO_ACTION";
    }

    public void compareData(LawFirmRecord storedRecord, String apiData, String websiteData) {
        this.apiData = apiData;
        this.websiteData = websiteData;

        boolean apiMatches = apiData != null
                && apiData.contains(storedRecord.address())
                && apiData.contains(storedRecord.phoneNumber());

        boolean webMatches = websiteData != null
                && websiteData.contains(storedRecord.address())
                && websiteData.contains(storedRecord.phoneNumber());

        if (apiMatches && webMatches) {
            resultType = "UNCHANGED";
        } else if (Objects.equals(apiData, "INCOMPLETE") || Objects.equals(websiteData, "INCOMPLETE")) {
            resultType = "MANUAL_REVIEW";
        } else {
            resultType = "UPDATE_NEEDED";
        }
    }

    public void labelResult() {
        summary = switch (resultType) {
            case "UNCHANGED" -> "No changes were found for this law firm record.";
            case "UPDATE_NEEDED" -> "New information was found. The record may need an update.";
            case "MANUAL_REVIEW" -> "The system could not confirm the data. Manual review is required.";
            default -> "Verification result is not available.";
        };
    }
}