package ph.edu.dlsu.rsearch_v3;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import java.util.Optional;

public class ActivityHistoryController {

    @FXML private TableView<ActivityLog> historyTable;
    @FXML private TableColumn<ActivityLog, String> timestampColumn;
    @FXML private TableColumn<ActivityLog, String> userColumn;
    @FXML private TableColumn<ActivityLog, String> actionColumn;
    @FXML private TableColumn<ActivityLog, String> detailsColumn;

    private AdminDashboardController mainController;
    private CsvDataManager csvDataManager;

    @FXML
    public void initialize() {
        csvDataManager = new CsvDataManager();
        timestampColumn.setCellValueFactory(new PropertyValueFactory<>("timestamp"));
        userColumn.setCellValueFactory(new PropertyValueFactory<>("username"));
        actionColumn.setCellValueFactory(new PropertyValueFactory<>("action"));
        detailsColumn.setCellValueFactory(new PropertyValueFactory<>("details"));
        loadHistory();
    }

    public void setMainController(AdminDashboardController mainController) {
        this.mainController = mainController;
    }


    @FXML
    private void handleRefresh() {
        loadHistory();
    }

    private void loadHistory() {
        historyTable.setItems(FXCollections.observableArrayList(csvDataManager.readAllActivityLogs()));
    }

    @FXML
    private void handleDownloadLog() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Activity Log");
        fileChooser.setInitialFileName("activity_log_" + System.currentTimeMillis() + ".csv");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV files (*.csv)", "*.csv"));

        File file = fileChooser.showSaveDialog(historyTable.getScene().getWindow());

        if (file != null) {
            try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
                // Write Header
                writer.println("timestamp,username,action,details");

                // Write Data
                List<ActivityLog> logs = csvDataManager.readAllActivityLogs();
                for (ActivityLog log : logs) {
                    writer.printf("\"%s\",\"%s\",\"%s\",\"%s\"\n",
                            log.getTimestamp(), log.getUsername(), log.getAction(), log.getDetails().replace("\"", "\"\""));
                }

                // Log this download action
                String currentUser = SessionManager.getInstance().getCurrentUser().getUsername();
                csvDataManager.logActivity(currentUser, "Log Downloaded", "Activity log downloaded to " + file.getName());

            } catch (IOException e) {
                e.printStackTrace();
                showAlert("File Error", "Could not save the activity log file.");
            }
        }
    }

    // Helper method for showing alerts
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void handleClearHistory() {
        Alert confirmationDialog = new Alert(Alert.AlertType.CONFIRMATION);
        confirmationDialog.setTitle("Confirm Action");
        confirmationDialog.setHeaderText("Clear All Activity History");
        confirmationDialog.setContentText("Are you sure you want to permanently delete all log entries? This action cannot be undone.");

        Optional<ButtonType> result = confirmationDialog.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            String currentUser = SessionManager.getInstance().getCurrentUser().getUsername();
            csvDataManager.logActivity(currentUser, "History Cleared", "User initiated clearing of the activity log.");
            csvDataManager.clearActivityLog();
            csvDataManager.logActivity("System", "History Cleared", "The activity log file was successfully cleared.");
            loadHistory();
        }
    }
}