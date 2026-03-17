package com.example.lawfirmverification.model;

import com.example.lawfirmverification.service.ApiClient;
import com.example.lawfirmverification.service.WebSearchService;
import lombok.Data;

import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicInteger;

@Data
public class VerificationRequest {
    private static final AtomicInteger REQUEST_COUNTER = new AtomicInteger(1000);
    private static final AtomicInteger RESULT_COUNTER = new AtomicInteger(1);

    private final int requestId;
    private final LocalDate requestDate;
    private String status;

    public VerificationRequest() {
        this.requestId = REQUEST_COUNTER.getAndIncrement();
        this.requestDate = LocalDate.now();
        this.status = "CREATED";
    }

    public void createRequest() {
        this.status = "CREATED";
    }

    public VerificationResult startProcess(LawFirmRecord record,
                                           ApiClient apiClient,
                                           WebSearchService webSearchService) {
        this.status = "RUNNING";

        record.displayRecord();
        String apiData = apiClient.fetchExternalData(record);
        String websiteData = webSearchService.searchWebsite(record);
        String screenshot = webSearchService.captureScreenshot(record);

        VerificationResult result = new VerificationResult(RESULT_COUNTER.getAndIncrement());
        result.compareData(record, apiData, websiteData);
        result.setScreenshotPath(screenshot);
        result.labelResult();

        this.status = "COMPLETED";
        return result;
    }
}