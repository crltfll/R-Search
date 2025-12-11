package ph.edu.dlsu.rsearch_v3;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

public class AdminDashboardController {

    @FXML private TabPane tabPane;

    @FXML private PaperManagementController paperManagementViewController;
    @FXML private UserManagementController userManagementViewController;
    @FXML private ActivityHistoryController activityHistoryController;

    @FXML
    public void initialize() {
        // Pass a reference of this main controller to each child controller.
        if (paperManagementViewController != null) {
            paperManagementViewController.setMainController(this);
        }
        if (userManagementViewController != null) {
            userManagementViewController.setMainController(this);
        }
        // This is the missing call that links the controllers.
        if (activityHistoryController != null) {
            activityHistoryController.setMainController(this);
        }
    }

    /**
     * This is the single, centralized logout method for the entire admin dashboard.
     */
    public void handleLogout() {
        try {
            SessionManager.getInstance().clearSession();
            Stage stage = (Stage) tabPane.getScene().getWindow();
            if (stage == null) return; // Failsafe

            Parent root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("LoginView.fxml")));
            Scene scene = new Scene(root);
            scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/ph/edu/dlsu/rsearch_v3/styles.css")).toExternalForm());
            stage.setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}