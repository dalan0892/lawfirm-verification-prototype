package com.example.lawfirmverification.controller;

import com.example.lawfirmverification.model.LawFirmRecord;
import com.example.lawfirmverification.model.Report;
import com.example.lawfirmverification.model.User;
import com.example.lawfirmverification.model.VerificationRequest;
import com.example.lawfirmverification.model.VerificationResult;
import com.example.lawfirmverification.service.ApiClient;
import com.example.lawfirmverification.service.DatabaseClient;
import com.example.lawfirmverification.service.ReportService;
import com.example.lawfirmverification.service.WebSearchService;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.LocalDate;
import java.util.List;

public class MainController {

    @FXML
    private TableView<LawFirmRecord> recordTable;
    @FXML
    private TableColumn<LawFirmRecord, String> firmColumn;
    @FXML
    private TableColumn<LawFirmRecord, String> stateColumn;
    @FXML
    private TableColumn<LawFirmRecord, String> countyColumn;

    @FXML
    private Label requestStatusLabel;
    @FXML
    private Label resultTypeLabel;
    @FXML
    private TextArea detailsArea;

    @FXML
    private Button verifyButton;
    @FXML
    private Button approveButton;
    @FXML
    private Button reviewButton;
    @FXML
    private Button reportButton;

    private final DatabaseClient databaseClient = new DatabaseClient();
    private final ApiClient apiClient = new ApiClient();
    private final WebSearchService webSearchService = new WebSearchService();
    private final Report report = new Report(1, LocalDate.now());
    private final ReportService reportService = new ReportService(List.of("user@company.com", "department.manager@company.com"));

    @SuppressWarnings("unused")
    private final User user = new User(1, "Verification User", "user@company.com", "USER");

    private final ObservableList<LawFirmRecord> records = FXCollections.observableArrayList();

    private VerificationResult currentResult;
    private LawFirmRecord currentRecord;
    private boolean currentResultSaved;
    private boolean suppressSelectionReset;

    @FXML
    public void initialize() {
        firmColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().firmName()));
        stateColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().state()));
        countyColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().county()));

        records.addAll(databaseClient.getLawFirmRecords());
        recordTable.setItems(records);

        verifyButton.setDisable(true);
        approveButton.setDisable(true);
        reviewButton.setDisable(true);
        reportButton.setDisable(false);

        requestStatusLabel.setText("Ready");
        resultTypeLabel.setText("No result yet");
        detailsArea.setText("Select a law firm record and click 'Start Verification'.");

        recordTable.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, newValue) -> {
            currentRecord = newValue;

            if (suppressSelectionReset) {
                return;
            }

            currentResult = null;
            currentResultSaved = false;

            approveButton.setDisable(true);
            reviewButton.setDisable(true);
            verifyButton.setDisable(newValue == null);

            requestStatusLabel.setText(newValue == null ? "Ready" : "Record selected");
            resultTypeLabel.setText("No result yet");

            if (newValue == null) {
                detailsArea.setText("Select a law firm record and click 'Start Verification'.");
            } else {
                detailsArea.setText("Selected Record\n" + newValue.displayRecord());
            }
        });
    }

    @FXML
    private void handleVerify() {
        currentRecord = recordTable.getSelectionModel().getSelectedItem();
        if (currentRecord == null) {
            showWarning("Selection Required", "Please select a law firm record first.");
            return;
        }

        VerificationRequest request = new VerificationRequest();
        request.createRequest();
        currentResult = request.startProcess(currentRecord, apiClient, webSearchService);
        currentResultSaved = false;

        requestStatusLabel.setText(request.getStatus());
        resultTypeLabel.setText(currentResult.getResultType());
        detailsArea.setText(buildDetails(currentRecord, currentResult));

        approveButton.setDisable(!"UPDATE_NEEDED".equals(currentResult.getResultType()));
        reviewButton.setDisable(!"MANUAL_REVIEW".equals(currentResult.getResultType()));
    }

    @FXML
    private void handleApproveUpdate() {
        if (currentResult == null || currentRecord == null) {
            showWarning("No Result", "Run verification before approving an update.");
            return;
        }

        if (!"UPDATE_NEEDED".equals(currentResult.getResultType())) {
            showWarning("Action Not Available", "Approve Update is only available for UPDATE_NEEDED results.");
            return;
        }

        currentResult.setActionStatus("UPDATE_APPROVED");

        if (!currentResultSaved) {
            report.addResult(currentResult);
            currentResultSaved = true;
        }

        LawFirmRecord updatedRecord = currentRecord.updateRecord(
                "77 River Rd, Hoboken, NJ",
                "201-555-2222"
        );

        suppressSelectionReset = true;
        int selectedIndex = records.indexOf(currentRecord);
        records.set(selectedIndex, updatedRecord);
        recordTable.getSelectionModel().select(updatedRecord);
        suppressSelectionReset = false;

        currentRecord = updatedRecord;

        detailsArea.setText(buildDetails(currentRecord, currentResult)
                + "\n\nAction saved: data update approved and record updated.");

        approveButton.setDisable(true);
    }

    @FXML
    private void handleFlagManualReview() {
        if (currentResult == null || currentRecord == null) {
            showWarning("No Result", "Run verification before flagging for manual review.");
            return;
        }

        if (!"MANUAL_REVIEW".equals(currentResult.getResultType())) {
            showWarning("Action Not Available", "Manual review is only available for MANUAL_REVIEW results.");
            return;
        }

        currentResult.setActionStatus("FLAGGED_FOR_MANUAL_REVIEW");

        if (!currentResultSaved) {
            report.addResult(currentResult);
            currentResultSaved = true;
        }

        detailsArea.setText(buildDetails(currentRecord, currentResult)
                + "\n\nAction saved: record flagged for manual review.");

        reviewButton.setDisable(true);
    }

    @FXML
    private void handleGenerateReport() {
        String sentReport = reportService.sendReport(report);
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Final Report");
        alert.setHeaderText("Verification report generated");
        alert.setContentText(sentReport);
        alert.showAndWait();
    }

    private String buildDetails(LawFirmRecord record, VerificationResult result) {
        return "Selected Record\n"
                + record.displayRecord() + "\n\n"
                + "Verification Result\n"
                + "Type: " + result.getResultType() + "\n"
                + "Summary: " + result.getSummary() + "\n"
                + "Date: " + result.getVerificationDate() + "\n"
                + "API Data: " + result.getApiData() + "\n"
                + "Website Data: " + result.getWebsiteData() + "\n"
                + "Screenshot: " + result.getScreenshotPath() + "\n"
                + "Action Status: " + result.getActionStatus();
    }

    private void showWarning(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}