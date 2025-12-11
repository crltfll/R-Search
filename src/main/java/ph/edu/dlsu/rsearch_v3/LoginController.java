package ph.edu.dlsu.rsearch_v3;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

@SuppressWarnings("CallToPrintStackTrace")
public class LoginController {
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;
    @FXML private Button createAccountButton;
    @FXML private Button exitButton;

    private final SearchProvider dataManager = new CsvDataManager();

    @FXML
    private void handleLogin() {
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Username and password cannot be empty.");
            return;
        }

        User user = dataManager.authenticateUser(username, password);

        if (user != null) {
            SessionManager.getInstance().setCurrentUser(user);
            Stage stage = (Stage) usernameField.getScene().getWindow();
            // The createDashboard() method from AdminUser or StudentUser is called here
            Parent dashboard = user.createDashboard();
            if (dashboard != null) {
                Scene scene = new Scene(dashboard);

                scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/ph/edu/dlsu/rsearch_v3/styles.css")).toExternalForm());
                stage.setScene(scene);
            } else {
                errorLabel.setText("Failed to load dashboard.");
            }
        } else {
            errorLabel.setText("Invalid username or password.");
        }
    }

    @FXML
    private void handleShowCreateAccount(ActionEvent event) {
        try {
            Stage stage = (Stage) createAccountButton.getScene().getWindow();
            Parent root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("CreateAccountView.fxml")));
            Scene scene = stage.getScene();
            scene.setRoot(root);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleExit() {
        Platform.exit();
    }
}