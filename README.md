# Law Firm Verification Prototype

This project is a basic Java 17 + Maven + JavaFX prototype for the **Verify Selected Law Firm Record and Display Verification Result** feature.

## What the prototype does
- Shows a list of mock law firm records
- Allows the user to select a record
- Starts a verification process
- Uses mocked `ApiClient` and `WebSearchService` classes
- Returns one of three results:
  - `UNCHANGED`
  - `UPDATE_NEEDED`
  - `MANUAL_REVIEW`
- Lets the user approve an update or flag a record for manual review
- Generates a simple final report

## Project structure
- `model` contains the core classes from Assignment 1
- `service` contains mocked database/API/search/report services
- `controller` contains JavaFX UI logic
- `app` contains the JavaFX entry point
- `main.fxml` defines the JavaFX user interface

## Requirements
- Java 17
- Maven 3.9+

## Run instructions
From the project root, run:

```bash
mvn clean javafx:run
```

You can also open the project in IntelliJ IDEA and run `MainApp` after Maven dependencies are loaded.

## Notes for grader
This is a prototype. The database, API client, and website search service are mocked with sample data to demonstrate the feature workflow.
